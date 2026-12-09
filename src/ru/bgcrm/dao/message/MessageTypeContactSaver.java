package ru.bgcrm.dao.message;

import java.sql.Connection;
import java.util.List;

import org.bgerp.app.cfg.ConfigMap;
import org.bgerp.app.l10n.Localizer;
import org.bgerp.model.base.IdTitle;
import org.bgerp.model.msg.Message;
import org.bgerp.plugin.kernel.Plugin;
import org.bgerp.util.Dynamic;

import ru.bgcrm.model.process.Process;
import ru.bgcrm.struts.form.DynActionForm;

public abstract class MessageTypeContactSaver {
    private static final Localizer l = Plugin.INSTANCE.getLocalizer();

    private static final List<IdTitle> STANDARD_MODE_LIST = List.of(
        new IdTitle(1, l.l("Save")),
        new IdTitle(0, l.l("Do not save"))
    );

    public MessageTypeContactSaver(ConfigMap config) throws Exception {}

    /**
     * @return different save modes, e.g email or domain
     */
    @Dynamic
    public List<IdTitle> getSaveModes() {
        return STANDARD_MODE_LIST;
    }

    public abstract void saveContact(DynActionForm form, Connection con, Message message, Process process, int saveMode) throws Exception;
}
