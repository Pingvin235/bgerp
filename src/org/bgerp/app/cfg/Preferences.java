package org.bgerp.app.cfg;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bgerp.app.exception.BGMessageException;
import org.bgerp.util.Log;

import ru.bgcrm.dao.ConfigDAO;
import ru.bgcrm.model.Config;
import ru.bgcrm.util.Utils;
import ru.bgcrm.model.Pair;

/**
 * {@link ConcurrentHashMap} based implementation of {@link ConfigMap}
 *
 * @author Shamil Vakhitov
 */
public class Preferences extends ConfigMap {
    private static final Log log = Log.getLog();

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{@([\\w\\.:]+)\\}");

    /**
     * Inserts includes placed with <pre>include.ID=1</pre> expressions
     * @param configDao configuration retriever
     * @param source the source
     * @param config the configuration
     * @param validate check existence of includes configurations, variables
     * @return new configuration with included parts
     * @throws BGMessageException
     * @throws SQLException
     */
    public static ConfigMap processIncludes(ConfigDAO configDao, String source, String config, boolean validate) throws BGMessageException, SQLException {
        Iterable<Pair<String, String>> includes = getIncludes(configDao, new Preferences(source, config), validate);
        return new Preferences(source, config, includes, validate);
    }

    /**
     * Selects includes from global configuration like: {@code include.<ID>=1}
     * @param configDao configuration retriever
     * @param config the configuration, containing includes
     * @param validate whether to throw an exception when an included configuration is not found
     * @return pairs of source with config
     * @throws BGMessageException validation exception
     * @throws SQLException
     */
    private static Iterable<Pair<String, String>> getIncludes(ConfigDAO configDao, ConfigMap config, boolean validate) throws BGMessageException, SQLException {
        List<Pair<String, String>> result = new ArrayList<>();

        for (Map.Entry<String, String> me : config.sub(Config.INCLUDE_PREFIX).entrySet()) {
            int configId = Utils.parseInt(me.getKey());

            boolean load = Utils.parseBoolean(me.getValue());
            if (load && configId > 0) {
                Config include = configDao.getGlobalConfig(configId);
                if (include == null) {
                    String message = "Not found included config: {}";
                    if (validate) throw new BGMessageException(message, configId);
                    log.error(message, configId);
                    continue;
                }
                result.add(new Pair<>(include.source(), include.getData()));
            }
        }

        return result;
    }

    protected final ConcurrentHashMap<String, String> data = new ConcurrentHashMap<>();

    public Preferences() {
        this("", "");
    }

    public Preferences(String config) {
        this("", config);
    }

    public Preferences(String source, String config) {
        super(source);
        try {
            loadData(config, this.data, null, false);
        } catch (Exception e) {
            log.error(e);
        }
    }

    Preferences(String source, String config, Iterable<Pair<String, String>> includes, boolean validate) throws BGMessageException {
        super(source);
        loadData(config, this.data, includes, validate);
    }

    @Override
    public String get(String key, String def) {
        final String result = data.get(key);
        return result != null ? result : def;
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        return data.entrySet();
    }

    @Override
    public String put(String key, String value) {
        clearConfigs();
        return data.put(key, value);
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        data.putAll(m);
    }

    public Map<String, String> getDataMap() {
        return data;
    }

    public void removeSub(String prefix) {
        for (String key : data.keySet()) {
            if (key.startsWith(prefix)) {
                data.remove(key);
            }
        }
        clearConfigs();
    }

    /**
     * Loads configuration file to map
     * @param bundleName file name without '.properties' extension
     * @param data target map
     * @param validate check used in values variables
     */
    protected void loadBundle(String bundleName, Map<String, String> data, boolean validate) {
        File file = new File(bundleName.replace('.', '/') + ".properties");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            MultilineContext context = new MultilineContext();

            String line = null;
            while ((line = reader.readLine()) != null)
                loadDataEntry(context, data, line.trim(), validate);
        } catch (Exception e) {
            log.error(e);
        }
    }

    private void loadData(String config, Map<String, String> data, Iterable<Pair<String, String>> includes, boolean validate) throws BGMessageException {
        MultilineContext context = new MultilineContext();

        for (String line : Utils.maskNull(config).split("\n"))
            loadDataEntry(context, data, line.trim(), validate);

        if (includes != null)
            for (var pair : includes)
                loadData(pair.getSecond(), data, null, validate);
    }

    /**
     * Loads a single key value pair
     * @param context context for handling multiline values
     * @param data target map
     * @param line key-value line
     * @param validate check variables in values
     * @throws BGMessageException
     */
    private void loadDataEntry(MultilineContext context, Map<String, String> data, String line, boolean validate) throws BGMessageException {
        // remove terminating non-printable chars
        line = line.replaceAll("\\p{C}+$", "");

        if (line.startsWith("#"))
            return;

        line = insertVariables(line, data, validate);

        // end of multiline
        if (line.equals(context.endOfLine)) {
            data.put(context.key, context.multiline.toString());
            context.endOfLine = null;
            context.multiline.setLength(0);
            return;
        }
        // concat multiline
        if (context.endOfLine != null) {
            context.multiline.append(line).append("\n");
            return;
        }

        int pos = line.indexOf("=");
        if (pos > 0) {
            if (line.charAt(pos - 1) == '+') {
                pos--;
                String key = line.substring(0, pos);
                String value = line.substring(pos + 2);

                if (data.containsKey(key))
                    value = data.get(key) + value;

                data.put(key, value);
            } else {
                String key = line.substring(0, pos);
                String value = line.substring(pos + 1);

                // begin of multiline
                if (value.startsWith(MultilineContext.MULTILINE_PREFIX)) {
                    context.key = key;
                    context.endOfLine = value.substring(MultilineContext.MULTILINE_PREFIX_LENGTH);
                    return;
                }

                data.put(key, value);
            }
        }
    }

    private String insertVariables(String line, Map<String, String> data, boolean validate) throws BGMessageException {
        final String delim = ":";
        final String inc = "inc";

        StringBuffer result = null;

        line = line
            .replace(".+.", ".{@" + inc + delim + "cnt}.")
            .replace(".-.", ".{@cnt}.");

        int pointer = 0;

        Matcher m = VARIABLE_PATTERN.matcher(line);
        while (m.find()) {
            if (result == null) {
                result = new StringBuffer(line.length() + 16);
            }

            result.append(line.substring(pointer, m.start()));

            String variable = m.group(1);

            // instruction like @inc:
            String[] tokens = variable.split(delim);
            if (tokens.length == 2) {
                if (inc.equals(tokens[0])) {
                    String val = data.get(tokens[1]);
                    if (val != null)
                        data.put(tokens[1], String.valueOf(Utils.parseInt(val) + 1));
                    // create counter if doesn't exist
                    else
                        data.put(tokens[1], "1");
                    variable = tokens[1];
                } else if (validate)
                    throw new BGMessageException("Unknown operation: {}", tokens[0]);
            }

            String value = data.get(variable);

            if (value != null)
                result.append(value);
            else {
                if (validate) throw new BGMessageException("Variable is not found: {}", variable);
                // variables not found are left "as is", this is necessary for their later substitution
                result.append(m.group(0));
            }

            pointer = m.end();
        }

        if (result != null) {
            result.append(line.substring(pointer));
            return result.toString();
        }

        return line;
    }

    @Deprecated
    public String set(String key, String value) {
        log.warndMethod("set", "put");
        return put(key, value);
    }
}
