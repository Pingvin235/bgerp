package org.bgerp.action.admin;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.struts.action.ActionForward;
import org.bgerp.action.base.BaseAction;
import org.bgerp.app.cfg.Preferences;
import org.bgerp.app.event.EventProcessor;
import org.bgerp.app.exception.BGMessageException;
import org.bgerp.model.Pageable;
import org.bgerp.util.sql.LikePattern;

import javassist.NotFoundException;
import ru.bgcrm.dao.ConfigDAO;
import ru.bgcrm.event.SetupChangedEvent;
import ru.bgcrm.model.Config;
import ru.bgcrm.model.Page;
import ru.bgcrm.plugin.PluginManager;
import ru.bgcrm.servlet.ActionServlet.Action;
import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.ConnectionSet;
import ru.bgcrm.util.sql.SingleConnectionSet;

@Action(path = "/admin/config")
public class ConfigAction extends BaseAction {
    static final String PATH_JSP = PATH_JSP_ADMIN + "/config";

    private static final ConfigVersionAction VERSIONS = new ConfigVersionAction(Config.SOURCE_PREFIX);

    public ActionForward list(DynActionForm form, ConnectionSet conSet) throws Exception {
        Set<Integer> allowedConfigIds = Utils.toIntegerSet(form.getPermission().get("allowedConfigIds"));
        String filter = LikePattern.SUB.get(form.getParam("filter"));

        Pageable<Config> result = new Pageable<>(form);
        result.getPage().setPageIndex(Page.PAGE_INDEX_NO_PAGING);
        List<Config> resultList = result.getList();

        new ConfigDAO(conSet.getConnection()).search(result, allowedConfigIds, filter);
        Map<Integer, Config> configMap = resultList.stream().collect(Collectors.toMap(Config::getId, c -> c));

        for (Config config : new ArrayList<>(resultList)) {
            if (config.getParentId() <= 0)
                continue;

            Config parent = configMap.get(config.getParentId());
            // the null here can be in case of filtered resultList
            if (parent != null) {
                resultList.remove(config);
                parent.addIncluded(config);
            }
        }

        return html(conSet, form, PATH_JSP + "/list.jsp");
    }

    public ActionForward delete(DynActionForm form, ConnectionSet conSet) throws Exception {
        new ConfigDAO(conSet.getConnection()).delete(form.getId());

        return json(conSet, form);
    }

    public ActionForward get(DynActionForm form, ConnectionSet conSet) throws Exception {
        checkAllowedConfigIds(form);

        Config config = new ConfigDAO(conSet.getConnection()).get(form.getId());
        if (config != null)
            form.setResponseData("config", config);

        return html(conSet, form, PATH_JSP + "/update.jsp");
    }

    public ActionForward update(DynActionForm form, Connection con) throws Exception {
        checkAllowedConfigIds(form);

        ConfigDAO configDAO = new ConfigDAO(con);

        int id = form.getId();

        Config config = id > 0 ? configDAO.get(form.getId()) : new Config();

        if (config == null)
            throw new NotFoundException("Not found configuration with ID: " + id);

        config.setData(form.getParam("data", ""));
        config.setTitle(form.getParam("title"));
        config.setActive(Utils.parseBoolean(form.getParam("active")));

        boolean activeAllow = form.getPermission().getBoolean("activeAllow", true);
        if (!activeAllow && config.isActive())
            throw new BGMessageException("Activating a configuration is not allowed for you");

        if (Utils.isBlankString(config.getTitle()))
            throw new BGMessageException("Title is not specified");

        Preferences.processIncludes(configDAO, config.source(), config.getData(), true);

        modified(con, config, form);

        configDAO.update(config);

        if (config.isActive())
            configDAO.setActive(config.getId());

        EventProcessor.processEvent(new SetupChangedEvent(form), new SingleConnectionSet(con));

        form.setResponseData("config", config);

        return json(con, form);
    }

    private void checkAllowedConfigIds(DynActionForm form) throws BGMessageException {
        Set<Integer> allowedConfigIds = Utils.toIntegerSet(form.getPermission().get("allowedConfigIds"));
        if (CollectionUtils.isNotEmpty(allowedConfigIds) && !allowedConfigIds.contains(form.getId())) {
            throw new BGMessageException("You are not allowed to access this configuration");
        }
    }

    public ActionForward addIncluded(DynActionForm form, Connection con) throws Exception {
        String pluginId = form.getParam("pluginId");

        var config = new Config();
        config.setParentId(form.getId());

        if (Utils.notBlankString(pluginId)) {
            var plugin = PluginManager.getInstance().getFullPluginMap().get(pluginId);
            config.setData(plugin.getId() + ":enable=1\n");
            config.setTitle("Plugin " + plugin.getTitle());
        } else {
            config.setTitle(l.l("New config"));
        }

        modified(con, config, form);

        new ConfigDAO(con).update(config);

        EventProcessor.processEvent(new SetupChangedEvent(form), new SingleConnectionSet(con));

        return json(con, form);
    }

    public ActionForward versions(DynActionForm form, ConnectionSet conSet) throws Exception {
        return VERSIONS.versions(form, conSet);
    }

    public ActionForward versionGet(DynActionForm form, ConnectionSet conSet) throws Exception {
        return VERSIONS.get(form, conSet);
    }

    public ActionForward versionDelete(DynActionForm form, ConnectionSet conSet) throws Exception {
        return VERSIONS.delete(form, conSet);
    }
}