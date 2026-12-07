package ru.bgcrm.plugin.bgbilling.proto.model.helpdesk;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bgerp.model.base.Id;
import org.bgerp.model.file.FileData;
import org.bgerp.model.msg.Message;

import com.fasterxml.jackson.annotation.JsonProperty;

public class HdMessage extends Id {
    private int topicId = -1;
    /** Message.DIRECTION_INCOMING or Message.DIRECTION_OUTGOING */
    private int direction = 0;
    private int userIdFrom;
    private Date timeFrom;
    private int userIdTo;
    private Date timeTo;
    private String text;
    private boolean includes;
    private final List<FileData> attachList = new ArrayList<>();

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    public int getUserIdFrom() {
        return userIdFrom;
    }

    public void setUserIdFrom(int userIdFrom) {
        this.userIdFrom = userIdFrom;
        this.direction = userIdFrom <= 0 ? Message.DIRECTION_INCOMING : Message.DIRECTION_OUTGOING;
    }

    public int getUserIdTo() {
        return userIdTo;
    }

    public void setUserIdTo(int userIdTo) {
        this.userIdTo = userIdTo;
    }

    @JsonProperty("dateFrom")
    public Date getTimeFrom() {
        return timeFrom;
    }

    public void setTimeFrom(Date fromTime) {
        this.timeFrom = fromTime;
    }

    @JsonProperty("dateTo")
    public Date getTimeTo() {
        return timeTo;
    }

    public void setTimeTo(Date toTime) {
        this.timeTo = toTime;
    }

    @JsonProperty("body")
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void addAttach(FileData file) {
        attachList.add(file);
    }

    public List<FileData> getAttachList() {
        return attachList;
    }

    public boolean isIncludes() {
        return includes;
    }

    public void setIncludes(boolean includes) {
        this.includes = includes;
    }
}