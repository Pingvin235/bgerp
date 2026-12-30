package org.bgerp.plugin.telegram;

import java.net.URI;
import java.sql.Connection;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.bgerp.app.cfg.Setup;
import org.bgerp.cache.UserCache;
import org.bgerp.dao.param.ParamValueDAO;
import org.bgerp.util.Log;
import org.telegram.telegrambots.meta.TelegramUrl;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updates.DeleteWebhook;
import org.telegram.telegrambots.meta.api.methods.updates.GetUpdates;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import com.google.common.annotations.VisibleForTesting;

import ru.bgcrm.model.user.User;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.SQLUtils;

public class Bot {
    private static final Log log = Log.getLog();

    private static final Set<String> SPECIAL_CHARACTERS = Set.of("_", "~", "`", ">", "#", "+", "-", "=", "|", "{", "}", ".", "!");

    private static final int UPDATES_LIMIT = 100;
    private static final int MAX_ERROR_DELAY_SECONDS = 60;
    private static final int CONFIG_CHECK_SECONDS = 30;
    private static final int STOP_WAIT_MILLIS = 5000;

    private static class UserData {
        private String login;
    }

    private static volatile Bot instance;
    private static List<Object> appliedSettings;
    private static ScheduledExecutorService configWatcher;

    private static String savedToken;
    private static int savedOffset;

    private final Map<String, UserData> userMap = new ConcurrentHashMap<>();

    private final TelegramApi api;
    private final String token;

    private volatile boolean running;
    private volatile int offset;
    private Thread pollingThread;

    @VisibleForTesting
    Bot() {
        this.api = null;
        this.token = null;
    }

    private Bot(TelegramApi api, String token, int offset) {
        this.api = api;
        this.token = token;
        this.offset = offset;
    }

    public static Bot getInstance() {
        return instance;
    }

    public static synchronized void start() {
        try {
            startBot(Setup.getSetup().getConfig(Config.class));
        } catch (Exception e) {
            log.error("Telegram bot start error", e);
        }

        if (configWatcher == null) {
            configWatcher = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "telegram-bot-config-watcher");
                t.setDaemon(true);
                return t;
            });
            configWatcher.scheduleWithFixedDelay(Bot::checkConfig, CONFIG_CHECK_SECONDS, CONFIG_CHECK_SECONDS, TimeUnit.SECONDS);
        }
    }

    public static synchronized void shutdown() {
        if (configWatcher != null) {
            configWatcher.shutdownNow();
            configWatcher = null;
        }
        stopBot();
        appliedSettings = null;
    }

    public static synchronized void checkConfig() {
        try {
            Config config = Setup.getSetup().getConfig(Config.class);
            if (config.getConnectionSettings().equals(appliedSettings))
                return;

            log.info("Telegram bot connection settings changed, restarting");
            stopBot();
            startBot(config);
        } catch (Exception e) {
            log.error("Telegram bot config check error", e);
        }
    }

    private static void startBot(Config config) {
        appliedSettings = config.getConnectionSettings();

        if (!config.isBotStart()) {
            log.info("Telegram bot is disabled (telegram:botStart)");
            return;
        }

        int startOffset = config.getToken().equals(savedToken) ? savedOffset : 0;

        Bot bot = new Bot(new TelegramApi(config, buildTelegramUrl(config)), config.getToken(), startOffset);
        log.info("Starting telegram bot, proxy: " + config.getProxyType() + ":" + config.getProxyHost() + ":" + config.getProxyPort());
        bot.startPolling();
        instance = bot;
    }

    private static void stopBot() {
        Bot bot = instance;
        instance = null;
        if (bot != null) {
            bot.stopPolling();
            savedToken = bot.token;
            savedOffset = bot.offset;
        }
    }

    private void startPolling() {
        running = true;
        pollingThread = new Thread(this::pollLoop, "telegram-bot-polling");
        pollingThread.setDaemon(true);
        pollingThread.start();
        log.info("Telegram bot polling started");
    }

    private void stopPolling() {
        running = false;
        pollingThread.interrupt();
        api.close();
        try {
            pollingThread.join(STOP_WAIT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Telegram bot polling stopped");
    }

    private void pollLoop() {
        boolean webhookDeleted = false;
        int errors = 0;

        while (running) {
            try {
                if (!webhookDeleted) {
                    api.execute(new DeleteWebhook());
                    webhookDeleted = true;
                }

                GetUpdates getUpdates = GetUpdates.builder()
                        .offset(offset)
                        .limit(UPDATES_LIMIT)
                        .timeout(TelegramApi.POLLING_TIMEOUT)
                        .build();

                List<Update> updates = api.execute(getUpdates);
                errors = 0;

                for (Update update : updates) {
                    if (!running)
                        break;
                    offset = Math.max(offset, update.getUpdateId() + 1);
                    consume(update);
                }
            } catch (Exception e) {
                if (!running)
                    break;

                errors++;
                long delay = Math.min(MAX_ERROR_DELAY_SECONDS, 1L << Math.min(errors, 6));
                log.error("Error getting telegram updates, retry in " + delay + "s", e);
                try {
                    Thread.sleep(delay * 1000);
                } catch (InterruptedException ie) {
                    break;
                }
            }
        }
    }

    /**
     * Builds Bot API server address.
     * Priority:
     * <ol>
     * <li>{@code telegram:botUrlHost}, {@code telegram:botUrlSchema} (default {@code https}), {@code telegram:botUrlPort} (default by schema);</li>
     * <li>{@code telegram:botUrl} - legacy, only scheme, host and port are taken, a path is ignored with a warning;</li>
     * <li>default {@code https://api.telegram.org:443}.</li>
     * </ol>
     */
    @VisibleForTesting
    static TelegramUrl buildTelegramUrl(Config config) {
        if (Utils.notBlankString(config.getBotUrlHost()))
            return telegramUrl(config.getBotUrlSchema(), config.getBotUrlHost().trim(), config.getBotUrlPort());

        String botUrl = config.getBotUrl();
        if (Utils.isBlankString(botUrl))
            return TelegramUrl.DEFAULT_URL;

        URI uri = URI.create(botUrl.trim());

        if (Utils.notBlankString(uri.getPath()) && !"/".equals(uri.getPath()) && !"/bot".equals(uri.getPath()))
            log.warn("Path '{}' in telegram:botUrl is ignored, use telegram:botUrlSchema, telegram:botUrlHost, telegram:botUrlPort", uri.getPath());

        return telegramUrl(uri.getScheme(), uri.getHost(), uri.getPort());
    }

    private static TelegramUrl telegramUrl(String schema, String host, int port) {
        if (Utils.isBlankString(schema))
            schema = "https";
        schema = schema.trim().toLowerCase();

        if (port <= 0)
            port = "http".equals(schema) ? 80 : 443;

        log.info("Telegram Bot API URL: {}://{}:{}", schema, host, port);

        return TelegramUrl.builder()
                .schema(schema)
                .host(host)
                .port(port)
                .build();
    }

    @VisibleForTesting
    void consume(Update update) {
        try {
            processUpdate(update);
        } catch (Exception e) {
            log.error("Error processing telegram update", e);
        }
    }

    private void processUpdate(Update update) {
        if (!update.hasMessage())
            return;

        Message msg = update.getMessage();
        if (!msg.isUserMessage() || !msg.hasText())
            return;

        Config config = Setup.getSetup().getConfig(Config.class);
        String text = msg.getText().trim();
        String command = text.toLowerCase();
        String chatId = Long.toString(msg.getChatId());

        log.debug("Message: {}", command);

        if (command.equals("/start")) {
            sendMessage(chatId, config.getMsgDefaultAnswer());
            return;
        }
        if (command.equals("/login")) {
            userMap.put(chatId, new UserData());
            sendMessage(chatId, config.getMsgAskLogin());
            return;
        }
        if (command.equals("/getid")) {
            userMap.remove(chatId);
            sendMessage(chatId, "Your telegramId=" + chatId);
            return;
        }
        if (command.equals("/help")) {
            userMap.remove(chatId);
            sendMessage(chatId, config.getMsgUrlHelp());
            return;
        }

        UserData userData = userMap.get(chatId);
        if (userData == null)
            return;

        if (userData.login == null) {
            userData.login = text;
            sendMessage(chatId, config.getMsgAskPassword());
            return;
        }

        User user = UserCache.getUser(userData.login);
        if (user == null || !text.equals(UserCache.password(user.getId()))) {
            sendMessage(chatId, config.getMsgWrongPassword());
            userMap.put(chatId, new UserData());
            sendMessage(chatId, config.getMsgAskLogin());
            return;
        }

        Connection con = Setup.getSetup().getDBConnectionFromPool();
        try {
            ParamValueDAO paramDAO = new ParamValueDAO(con);
            paramDAO.updateParamText(user.getId(), config.getUserParamId(), chatId);
            con.commit();
            userMap.remove(chatId);
            sendMessage(chatId, config.getMsgLinkChange());
        } catch (Exception ex) {
            log.error("Error storing subscription in Telegram ", ex);
        } finally {
            SQLUtils.closeConnection(con);
        }
    }

    void sendMessage(String chatId, String text) {
        sendMessage(chatId, text, null);
    }

    void sendMessage(String chatId, String text, String parseMode) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode(parseMode)
                .build();
        try {
            api.execute(message);
        } catch (TelegramApiException e) {
            log.error("Message was not sent ", e);
        }
    }

    @VisibleForTesting
    String escapeSpecialCharacters(String message) {
        return Arrays.stream(message.split("")).map((c) -> {
            if (SPECIAL_CHARACTERS.contains(c)) return "\\" + c;
            else return c;
        }).collect(Collectors.joining());
    }
}