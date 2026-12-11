package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class PermissionSetNotFoundException extends NotFoundException {
    public PermissionSetNotFoundException(int id) {
        super("Permission set not found with ID: " + id);
    }
}
