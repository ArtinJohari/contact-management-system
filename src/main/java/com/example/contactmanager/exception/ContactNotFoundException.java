
package com.example.contactmanager.exception;

public class ContactNotFoundException extends RuntimeException {

    public ContactNotFoundException(Long contactId) {
        super("Contact not found with ID: " + contactId);
    }
}
