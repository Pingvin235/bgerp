package org.bgerp.app.exception.nf;

import javassist.NotFoundException;

public class CustomerNotFoundException extends NotFoundException {
    public CustomerNotFoundException(int id) {
        super("Customer not found with ID: " + id);
    }
}
