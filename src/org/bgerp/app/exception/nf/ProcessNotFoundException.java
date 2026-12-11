package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class ProcessNotFoundException extends NotFoundException {
    public ProcessNotFoundException(int id) {
        super("Process not found with ID: " + id);
    }
}
