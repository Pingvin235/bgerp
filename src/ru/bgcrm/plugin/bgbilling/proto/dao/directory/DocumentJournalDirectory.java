package ru.bgcrm.plugin.bgbilling.proto.dao.directory;

import java.util.List;

import org.bgerp.model.base.IdTitle;
import org.bgerp.model.user.iface.UserAccount;

import ru.bgcrm.plugin.bgbilling.DBInfo;
import ru.bgcrm.plugin.bgbilling.proto.dao.DocumentDAO;

public class DocumentJournalDirectory extends Directory<IdTitle> {
    public DocumentJournalDirectory(DBInfo dbInfo, int moduleId) {
        super(dbInfo, moduleId, "ru.bitel.bgbilling.plugins.documents.common.bean.DocumentJournal");
    }

    @Override
    protected List<IdTitle> list(UserAccount user) {
        return new DocumentDAO(user, dbInfo).journalList();
    }

    @Override
    protected IdTitle missingValue(int id) {
        return new IdTitle(id, IdTitle.unknown(id));
    }
}
