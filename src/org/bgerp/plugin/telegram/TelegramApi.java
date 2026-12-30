package org.bgerp.plugin.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.bgerp.util.Log;
import org.telegram.telegrambots.meta.TelegramUrl;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.bgcrm.util.Utils;

import java.io.Closeable;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Minimal Telegram Bot API client on Apache HttpClient 4.5.
 * Replaces OkHttpTelegramClient from telegrambots-client, uses only telegrambots-meta models.
 */
class TelegramApi implements Closeable {
    private static final Log log = Log.getLog();

    static final int POLLING_TIMEOUT = 50;

    private final ObjectMapper mapper = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);
    private final CloseableHttpClient httpClient;
    private final String baseUrl;

    TelegramApi(Config config, TelegramUrl telegramUrl) {
        this.baseUrl = telegramUrl.getSchema() + "://" + telegramUrl.getHost() + ":" + telegramUrl.getPort()
                + "/bot" + config.getToken() + "/";
        this.httpClient = buildHttpClient(config);
    }

    /**
     * Executes a Bot API method.
     *
     * @param method the method, e.g. {@code SendMessage}, {@code GetUpdates}
     * @return the deserialized result
     * @throws TelegramApiException validation, network, or API error
     */
    <T extends Serializable, M extends BotApiMethod<T>> T execute(M method) throws TelegramApiException {
        method.validate();

        HttpPost post = new HttpPost(baseUrl + method.getMethod());
        try {
            post.setEntity(new StringEntity(mapper.writeValueAsString(method), ContentType.APPLICATION_JSON));
            try (CloseableHttpResponse response = httpClient.execute(post)) {
                String body = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                return method.deserializeResponse(body);
            }
        } catch (IOException e) {
            throw new TelegramApiException("Unable to execute " + method.getMethod() + " method", e);
        }
    }

    @Override
    public void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            log.error(e);
        }
    }

    private static CloseableHttpClient buildHttpClient(Config config) {
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(75_000)
                .setConnectionRequestTimeout(75_000)
                .setSocketTimeout((POLLING_TIMEOUT + 25) * 1000)
                .build();

        HttpClientBuilder builder = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig);

        PoolingHttpClientConnectionManager connectionManager;

        String proxyType = config.getProxyType() == null ? "" : config.getProxyType().trim().toUpperCase();
        boolean proxy = Utils.notBlankString(config.getProxyHost());
        int proxyPort = Utils.parseInt(config.getProxyPort(), -1);

        if (proxy && proxyType.startsWith("SOCKS")) {
            Proxy socks = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(config.getProxyHost(), proxyPort));
            Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                    .register("http", new SocksPlainSocketFactory(socks))
                    .register("https", new SocksSslSocketFactory(socks))
                    .build();
            connectionManager = new PoolingHttpClientConnectionManager(registry);
        } else {
            connectionManager = new PoolingHttpClientConnectionManager();
            if (proxy && proxyType.equals("HTTP"))
                builder.setProxy(new HttpHost(config.getProxyHost(), proxyPort));
            else if (proxy)
                log.warn("Unsupported telegram:proxyType: {}, proxy is not used", config.getProxyType());
        }

        connectionManager.setMaxTotal(20);
        connectionManager.setDefaultMaxPerRoute(10);

        return builder.setConnectionManager(connectionManager).build();
    }

    private static class SocksPlainSocketFactory extends PlainConnectionSocketFactory {
        private final Proxy proxy;

        SocksPlainSocketFactory(Proxy proxy) {
            this.proxy = proxy;
        }

        @Override
        public Socket createSocket(HttpContext context) {
            return new Socket(proxy);
        }
    }

    private static class SocksSslSocketFactory extends SSLConnectionSocketFactory {
        private final Proxy proxy;

        SocksSslSocketFactory(Proxy proxy) {
            super(SSLContexts.createDefault());
            this.proxy = proxy;
        }

        @Override
        public Socket createSocket(HttpContext context) {
            return new Socket(proxy);
        }
    }
}