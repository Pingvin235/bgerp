package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class ProcessTypeNotFoundException extends NotFoundException {
    public ProcessTypeNotFoundException(int id) {
        super("Process type not found with ID: " + id);
    }
}
