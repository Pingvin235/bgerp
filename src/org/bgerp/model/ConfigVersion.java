package org.bgerp.model;

import java.util.Date;

import org.bgerp.model.base.Id;

public class ConfigVersion extends Id {
    private int userId;
    private Date time;
    private String config;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String data) {
        this.config = data;
    }
}
