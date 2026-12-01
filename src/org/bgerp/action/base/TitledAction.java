package org.bgerp.action.base;

import org.bgerp.model.base.iface.Title;
import org.bgerp.util.Dynamic;

/**
 * Action with localized title
 *
 * @author Shamil Vakhitov
 */
@Dynamic
public class TitledAction implements Title {
    private final Class<? extends BaseAction> actionClass;
    private final Title titled;
    private final String href;

    public TitledAction(BaseAction action, Title titled, String href) {
        this.actionClass = action.getClass();
        this.titled = titled;
        this.href = href;
    }

    @Override
    public String getTitle() {
        return titled.getTitle();
    }

    /**
     * @return {@code <ACTION_PATH>:null, <ACTION_CLASS>:null} action new and old identifiers.
     * The same format, as used in {@code action.xml} files.
     */
    public String getAction() {
        return Actions.getByClass(actionClass).getId() + ":null, " + actionClass.getName() + ":null";
    }

    /**
     * @return href, used for user interfaces, passed to {@code <ui:menu-item>} tag
     */
    public String getHref() {
        return href;
    }
}