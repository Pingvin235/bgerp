package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class MessageNotFoundException extends NotFoundException {
    public MessageNotFoundException(int id) {
        super("Message not found with ID: " + id);
    }

    public MessageNotFoundException(String systemId) {
        super("Message not found with System ID: " + systemId);
    }
}
