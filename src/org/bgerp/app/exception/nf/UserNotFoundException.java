package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(int id) {
        super("User not found with ID: " + id);
    }
}
