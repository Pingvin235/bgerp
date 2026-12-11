package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class ParameterNotFoundException extends NotFoundException {
    public ParameterNotFoundException(int id) {
        super("Parameter not found with ID: " + id);
    }
}
