package org.bgerp.action.admin;

import java.sql.Connection;
import java.util.Date;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.struts.action.ActionForward;
import org.bgerp.action.base.BaseAction;
import org.bgerp.app.exception.BGMessageException;
import org.bgerp.app.exception.nf.ProcessQueueNotFoundException;
import org.bgerp.cache.ProcessQueueCache;
import org.bgerp.cache.ProcessTypeCache;
import org.bgerp.model.Pageable;
import org.bgerp.model.base.LastMod;

import ru.bgcrm.dao.process.QueueDAO;
import ru.bgcrm.model.process.queue.Queue;
import ru.bgcrm.servlet.ActionServlet.Action;
import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.ConnectionSet;

@Action(path = "/admin/process/queue")
public class ProcessQueueAction extends BaseAction {
    private static final String PATH_JSP = PATH_JSP_ADMIN + "/process/queue";

    private static final ConfigVersionAction VERSIONS = new ConfigVersionAction(Queue.SOURCE_PREFIX);

    public ActionForward queueList(DynActionForm form, Connection con) throws Exception {
        Set<Integer> queueIds = Utils.toIntegerSet(form.getPermission().get("allowedQueueIds"));

        new QueueDAO(con).searchQueue(new Pageable<>(form), queueIds, form.getParam("filter"));

        return html(con, form, PATH_JSP + "/list.jsp");
    }

    public ActionForward queueGet(DynActionForm form, Connection con) throws Exception {
        HttpServletRequest request = form.getHttpRequest();

        checkAllowedQueueIds(form);

        QueueDAO queueDAO = new QueueDAO(con);

        int id = form.getId();

        Queue queue = queueDAO.getQueue(id);
        if (queue != null) {
            queue.setProcessTypeIds(queueDAO.getQueueProcessTypeIds(id));
            form.setResponseData("queue", queue);
        }

        request.setAttribute("typeTreeRoot", ProcessTypeCache.getTypeTreeRoot());

        return html(con, form, PATH_JSP + "/update.jsp");
    }

    public ActionForward queueUpdate(DynActionForm form, Connection con) throws Exception {
        checkAllowedQueueIds(form);

        QueueDAO queueDAO = new QueueDAO(con);

        Queue queue = new Queue();
        queue.setId(form.getId());
        queue.setTitle(form.getParam("title"));
        queue.setConfig(form.getParam("config"));
        queue.setProcessTypeIds(form.getParamValues("type"));
        queue.setLastMod(new LastMod(form.getUserId(), new Date()));

        modified(con, queueDAO.getQueue(form.getId()), form);

        queueDAO.updateQueue(queue, form.getUserId());

        form.setResponseData("queue", queue);

        ProcessQueueCache.flush(con);

        return json(con, form);
    }

    public ActionForward queueDuplicate(DynActionForm form, Connection con) throws Exception {
        var dao = new QueueDAO(con);

        var queue = dao.getQueue(form.getId());
        if (queue == null)
            throw new ProcessQueueNotFoundException(form.getId());
        queue.setProcessTypeIds(dao.getQueueProcessTypeIds(queue.getId()));

        queue.setId(-1);
        queue.setTitle(queue.getTitle() + " " + l.l("Copy"));

        dao.updateQueue(queue, form.getUserId());

        form.setResponseData("queue", queue);

        ProcessQueueCache.flush(con);

        return json(con, form);
    }

    public ActionForward queueDelete(DynActionForm form, Connection con) throws Exception {
        checkAllowedQueueIds(form);

        new QueueDAO(con).delete(form.getId());

        ProcessQueueCache.flush(con);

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

    private void checkAllowedQueueIds(DynActionForm form) throws BGMessageException {
        Set<Integer> queueIds = Utils.toIntegerSet(form.getPermission().get("allowedQueueIds"));
        if (CollectionUtils.isNotEmpty(queueIds) && !queueIds.contains(form.getId())) {
            throw new BGMessageException("You are not allowed to access this queue");
        }
    }
}
