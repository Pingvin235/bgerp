package ru.bgcrm.struts.action.admin;

import org.apache.struts.action.ActionForward;
import org.bgerp.action.base.BaseAction;
import org.bgerp.app.cfg.bean.Bean;
import org.bgerp.app.event.iface.Event;
import org.bgerp.app.event.iface.EventListener;
import org.bgerp.app.exception.BGMessageException;
import org.bgerp.util.Log;

import ru.bgcrm.event.RunClassRequestEvent;
import ru.bgcrm.servlet.ActionServlet.Action;
import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.sql.ConnectionSet;

@Action(path = "/admin/dynamic")
public class DynamicAction extends BaseAction {
    private final static Log log = Log.getLog();

    public ActionForward runDynamicClass(DynActionForm form, ConnectionSet conSet) throws Exception {
        log.warnd("Used deprecated 'runDynamicClass' action call, use 'runClass' instead.");

        String className = form.getParam("class");

        String ifaceType = form.getParam("iface", "event");
        if ("event".equals(ifaceType)) {
            @SuppressWarnings("unchecked")
            EventListener<Event> listener = (EventListener<Event>) Bean.newInstance(className);
            listener.notify(new RunClassRequestEvent(form), conSet);
        }
        // running the Runnable interface
        else {
            Class<?> clazz = null;
            try {
                clazz = Bean.getClass(className);
            } catch (ClassNotFoundException e) {
                throw new BGMessageException("Class not found: {}", className);
            }

            if (Runnable.class.isAssignableFrom(clazz)) {
                boolean sync = form.getParamBoolean("sync");
                if (sync)
                    ((Runnable) clazz.getDeclaredConstructor().newInstance()).run();
                else
                    new Thread((Runnable) clazz.getDeclaredConstructor().newInstance()).start();
            } else {
                throw new BGMessageException("Class does not implement java.lang.Runnable: {}", className);
            }
        }

        return json(conSet, form);
    }
}