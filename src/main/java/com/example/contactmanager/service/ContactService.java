
package com.example.contactmanager.service;

import com.example.contactmanager.model.Contact;

import java.util.List;

public interface ContactService {

    // Add a new contact
    Contact createContact(Contact contact);

    // Get all contacts
    List<Contact> getAllContacts();

    // Get a contact by ID
    Contact getContactById(Long contactId);

    // Update an existing contact
    Contact updateContact(Long contactId, Contact contact);

    // Delete a contact
    void deleteContact(Long contactId);

    // Search contacts
    List<Contact> searchContacts(String keyword);
}
