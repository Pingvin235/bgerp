package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class ProcessQueueNotFoundException extends NotFoundException {
    public ProcessQueueNotFoundException(int id) {
        super("Process queue not found with ID: " + id);
    }
}
