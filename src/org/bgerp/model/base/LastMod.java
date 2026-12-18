package org.bgerp.model.base;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.bgerp.model.ConfigVersion;

import ru.bgcrm.struts.form.DynActionForm;
import ru.bgcrm.util.TimeUtils;

public class LastMod extends ConfigVersion {
    public LastMod() {
    }

    public LastMod(int userId, Date time) {
        setUserId(userId);
        setTime(time);
    }

    public LastMod(DynActionForm form) {
        try {
            setUserId(form.getParamInt("lastModUserId"));
            setTime(new SimpleDateFormat(TimeUtils.PATTERN_YYYYMMDDHHMMSS).parse(form.getParam("lastModTime")));
        } catch (ParseException e) {
            setUserId(form.getUserId());
            setTime(new Date());
        }
    }
}