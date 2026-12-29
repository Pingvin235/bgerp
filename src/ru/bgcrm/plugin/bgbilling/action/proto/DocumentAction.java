package ru.bgcrm.plugin.bgbilling.action.proto;

import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForward;
import org.bgerp.action.base.BaseAction;
import org.bgerp.app.exception.BGMessageExceptionWithoutL10n;

import ru.bgcrm.model.Period;
import ru.bgcrm.plugin.bgbilling.DBInfoManager;
import ru.bgcrm.plugin.bgbilling.Plugin;
import ru.bgcrm.plugin.bgbilling.proto.dao.DocumentDAO;
import ru.bgcrm.plugin.bgbilling.proto.dao.directory.DocumentJournalDirectory;
import ru.bgcrm.plugin.bgbilling.proto.dao.directory.DocumentTypeDirectory;
import ru.bgcrm.servlet.ActionServlet.Action;
import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.Utils;
import ru.bgcrm.util.sql.ConnectionSet;

@Action(path = "/user/plugin/bgbilling/proto/document")
public class DocumentAction extends BaseAction {
    private static final String PATH_JSP = Plugin.PATH_JSP_USER + "/document";

    @Override
    public ActionForward unspecified(DynActionForm form, ConnectionSet conSet) throws Exception {
        String billingId = form.getParam("billingId", Utils::notBlankString);
        Integer contractId = form.getParamInt("contractId", Utils::isPositive);

        var dbInfo = DBInfoManager.getInstance().getDbInfoMap().get(billingId);

        DocumentDAO dao = new DocumentDAO(form.getUser(), dbInfo);
        form.setResponseData("list",
                dao.list(contractId, form.getParam("title"), new Period(form.getParamDate("dateFrom"), form.getParamDate("dateTo"))));

        form.setResponseData("patterns", dao.getPatternList(contractId));
        form.setResponseData("types", dbInfo.directory(DocumentTypeDirectory.class).getValues(form.getUser()).values());
        form.setResponseData("journals", dbInfo.directory(DocumentJournalDirectory.class).getValues(form.getUser()).values());

        return html(conSet, form, PATH_JSP + "/contract_info.jsp");
    }

    public ActionForward generate(DynActionForm form, ConnectionSet conSet) throws Exception {
        String billingId = form.getParam("billingId", Utils::notBlankString);
        Integer contractId = form.getParamInt("contractId", Utils::isPositive);
        int patternId = form.getParamInt("patternId", Utils::isPositive);
        int journalId = form.getParamInt("journalId");
        int typeId = form.getParamInt("typeId");

        new DocumentDAO(form.getUser(), billingId).generate(contractId, patternId, journalId, typeId);

        return json(conSet, form);
    }

    public ActionForward download(DynActionForm form, ConnectionSet conSet) throws Exception {
        String billingId = form.getParam("billingId", Utils::notBlankString);
        Integer contractId = form.getParamInt("contractId", Utils::isPositive);
        int documentId = form.getIdOrThrow();

        var dao = new DocumentDAO(form.getUser(), billingId);

        var file = Utils.getFirst(dao.files(documentId));
        if (file == null)
            throw new BGMessageExceptionWithoutL10n("Документ не содержит файл");

        var fileData = dao.downloadFile(file.getId(), contractId);

        HttpServletResponse response = form.getHttpResponse();
        Utils.setFileNameHeaders(response, fileData.getTitle());

        OutputStream out = response.getOutputStream();
        out.write(fileData.getData());
        out.flush();

        return null;
    }
}