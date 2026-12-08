package org.bgerp.model.base;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.TimeUtils;

import com.fasterxml.jackson.annotation.JsonFormat;

public class LastMod {
    private int userId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = TimeUtils.PATTERN_YYYYMMDDHHMMSS)
    private Date time;

    public LastMod() {
    }

    public LastMod(int userId, Date time) {
        this.userId = userId;
        this.time = time;
    }

    public LastMod(DynActionForm form) {
        try {
            this.userId = form.getParamInt("lastModUserId");
            this.time = new SimpleDateFormat(TimeUtils.PATTERN_YYYYMMDDHHMMSS).parse(form.getParam("lastModTime"));
        } catch (ParseException e) {
            this.userId = form.getUserId();
            this.time = new Date();
        }
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date date) {
        this.time = date;
    }
}