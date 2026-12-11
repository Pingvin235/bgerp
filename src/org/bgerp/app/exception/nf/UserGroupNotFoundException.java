package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class UserGroupNotFoundException extends NotFoundException {
    public UserGroupNotFoundException(int id) {
        super("User group not found with ID: " + id);
    }
}
