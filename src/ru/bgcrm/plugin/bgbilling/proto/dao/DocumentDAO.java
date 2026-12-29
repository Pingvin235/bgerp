package ru.bgcrm.plugin.bgbilling.proto.dao;

import java.io.IOException;
import java.util.List;

import org.bgerp.model.base.IdTitle;
import org.bgerp.model.file.FileData;
import org.bgerp.model.user.iface.UserAccount;

import ru.bgcrm.model.Period;
import ru.bgcrm.plugin.bgbilling.DBInfo;
import ru.bgcrm.plugin.bgbilling.RequestJsonRpc;
import ru.bgcrm.plugin.bgbilling.dao.BillingDAO;
import ru.bgcrm.plugin.bgbilling.proto.dao.directory.DocumentJournalDirectory;
import ru.bgcrm.plugin.bgbilling.proto.dao.directory.DocumentTypeDirectory;
import ru.bgcrm.plugin.bgbilling.proto.dao.directory.UserInfoDirectory;
import ru.bgcrm.plugin.bgbilling.proto.model.BGServerFile;
import ru.bgcrm.plugin.bgbilling.proto.model.document.Document;

public class DocumentDAO extends BillingDAO {
    public static final String MODULE = "ru.bitel.bgbilling.plugins.documents";

    public DocumentDAO(UserAccount user, String billingId) {
        super(user, billingId);
    }

    public DocumentDAO(UserAccount user, DBInfo dbInfo) {
        super(user, dbInfo);
    }

    public List<IdTitle> getPatternList(int contractId) {
        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsPatternService", "getPatternList");
        req.setParamContractId(contractId);
        return readJsonValue(transferData.postDataReturn(req, user), List.class, IdTitle.class);
    }

    public List<IdTitle> typeList() {
        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsService", "documentTypeList");
        return readJsonValue(transferData.postDataReturn(req, user), List.class, IdTitle.class);
    }

    public List<IdTitle> journalList() {
        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsService", "documentJournalList");
        return readJsonValue(transferData.postDataReturn(req, user), List.class, IdTitle.class);
    }

    public List<Document> list(int contractId, String title, Period period) {
        var journalDir = dbInfo.directory(DocumentJournalDirectory.class);
        var typeDir = dbInfo.directory(DocumentTypeDirectory.class);
        var userDir = dbInfo.directory(UserInfoDirectory.class);

        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsService", "getDocumentList");
        req.setParamContractId(contractId);

        List<Document> result = readJsonValue(transferData.postDataReturn(req, user), List.class, Document.class);
        result.forEach(doc -> {
            doc.setJournalTitle(journalDir.get(user, doc.getJournalId()).getTitle());
            doc.setTypeTitle(typeDir.get(user, doc.getTypeId()).getTitle());
            doc.setUserTitle(userDir.get(user, doc.getUserId()).getName());
        });

        return result;
    }

    public List<BGServerFile> files(int documentId) {
        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsService", "getDocumentFileList");
        req.setParam("documentId", documentId);
        return readJsonValue(transferData.postDataReturn(req, user), List.class, BGServerFile.class);
    }

    public FileData downloadFile(int fileId, int contractId) throws IOException {
        return transferData.downloadFile( MODULE + "/downloadDocumentFile", fileId, contractId, user);
    }

    public Document generate(int contractId, int patternId, int journalId, int typeId) {
        RequestJsonRpc req = new RequestJsonRpc(MODULE, "DocumentsService", "generateDocument");
        req.setParamContractId(contractId);
        req.setParam("pattern", patternId);
        req.setParam("journal", journalId);
        req.setParam("type", typeId);
        return readJsonValue(transferData.postDataReturn(req, user), Document.class);
    }
}