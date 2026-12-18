package org.bgerp.action.admin;

import org.apache.struts.action.ActionForward;
import org.bgerp.action.base.BaseAction;
import org.bgerp.app.exception.BGIllegalArgumentException;
import org.bgerp.dao.ConfigVersionDAO;

import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.ConnectionSet;

public class ConfigVersionAction extends BaseAction {
    private static String PATH_JSP = ConfigAction.PATH_JSP + "/version";

    private final String sourcePrefix;

    public ConfigVersionAction(String sourcePrefix) {
        this.sourcePrefix = sourcePrefix;
    }

    public ActionForward versions(DynActionForm form, ConnectionSet conSet) throws Exception {
        form.setResponseData("list", new ConfigVersionDAO(conSet.getSlaveConnection()).list(source(form)));

        return html(conSet, form, PATH_JSP + "/list.jsp");
    }

    public ActionForward get(DynActionForm form, ConnectionSet conSet) throws Exception {
        form.setResponseData("version", new ConfigVersionDAO(conSet.getSlaveConnection()).get(source(form), form.getIdOrThrow()));

        return json(conSet, form);
    }

    public ActionForward delete(DynActionForm form, ConnectionSet conSet) throws Exception {
        new ConfigVersionDAO(conSet.getSlaveConnection()).delete(source(form), form.getParamValues("id"));

        return json(conSet, form);
    }

    private String source(DynActionForm form) throws BGIllegalArgumentException {
        return form.getParam("source", source -> Utils.notBlankString(source) && source.startsWith(sourcePrefix));
    }
}
