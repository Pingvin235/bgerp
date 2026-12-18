package ru.bgcrm.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bgerp.app.cfg.Preferences;
import org.bgerp.model.base.IdTitle;
import org.bgerp.model.base.LastMod;
import org.bgerp.model.base.iface.Modified;
import org.bgerp.util.Dynamic;

import ru.bgcrm.plugin.Plugin;
import ru.bgcrm.plugin.PluginManager;

/**
 * Key-value system configuration.
 *
 * @author Shamil Vakhitov
 */
public class Config extends IdTitle implements Modified {
    public static final String SOURCE_PREFIX = "c";

    public static final String INCLUDE_PREFIX = "include.";

    private boolean active;
    /** Raw data */
    private String data;
    /** Parent configuration ID */
    private int parentId;
    /** Included configurations */
    private List<Config> includes;
    private LastMod lastMod = new LastMod();

    /**
     * @return {@code true} if it's the main active configuration
     */
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public int getParentId() {
        return parentId;
    }

    public void setParentId(int parentId) {
        this.parentId = parentId;
    }

    /**
     * Adds included configuration
     * @param included the included configuration
     */
    public void addIncluded(Config included) {
        if (includes == null)
            includes = new ArrayList<>();
        includes.add(included);
        includes.sort((c1, c2) -> c1.title.compareTo(c2.title));
    }

    /**
     * Included configurations, sorted by title
     * @return the included configurations
     */
    @Dynamic
    public List<Config> getIncludes() {
        return includes;
    }

    @Override
    public String source() {
        return SOURCE_PREFIX + id;
    }

    @Override
    public LastMod getLastMod() {
        if (lastMod != null)
            lastMod.setConfig(data);
        return lastMod;
    }

    @Override
    public void setLastMod(LastMod value) {
        this.lastMod = value;
    }

    /**
     * Comma separated list of enabled plugins titles
     * @return the comma separated titles
     */
    @Dynamic
    public String getEnabledPluginsTitles() {
        var config = new Preferences(source(), data);
        return
            PluginManager.getInstance().getFullSortedPluginList().stream()
            .filter(p -> !p.isSystem() && p.isEnabled(config, "0"))
            .map(Plugin::getTitle)
            .collect(Collectors.joining(", "));
    }

    @Deprecated
    public List<Config> getIncludedList() {
        return getIncludes();
    }
}