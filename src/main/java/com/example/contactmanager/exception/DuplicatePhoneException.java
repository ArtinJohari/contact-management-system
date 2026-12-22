
package com.example.contactmanager.exception;

public class DuplicatePhoneException extends RuntimeException {

    public DuplicatePhoneException(String phoneNumber) {
        super("A contact with phone number "
                + phoneNumber + " already exists.");
    }
}
