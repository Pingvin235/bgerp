package org.bgerp.model.base.iface;

import org.bgerp.model.base.LastMod;

public interface Modified {
    public String source();

    public LastMod getLastMod();

    public void setLastMod(LastMod value);
}
