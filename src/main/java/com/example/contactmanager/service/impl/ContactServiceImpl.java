
package com.example.contactmanager.service.impl;

import com.example.contactmanager.exception.ContactNotFoundException;
import com.example.contactmanager.exception.DuplicatePhoneException;
import com.example.contactmanager.model.Contact;
import com.example.contactmanager.repository.ContactRepository;
import com.example.contactmanager.service.ContactService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;

    // Constructor Injection
    public ContactServiceImpl(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    // Add a new contact
    @Override
    public Contact createContact(Contact contact) {

        String phoneNumber = requireNonBlank(
                contact.getPhoneNumber(), "Phone number"
        );

        String normalizedPhone = normalizePhone(phoneNumber);

        if (contactRepository.existsByPhoneNumber(normalizedPhone)) {
            throw new DuplicatePhoneException(normalizedPhone);
        }

        Contact newContact = new Contact(
                requireNonBlank(contact.getFirstName(), "First name"),
                cleanOptional(contact.getLastName()),
                normalizedPhone,
                normalizeOptionalPhone(contact.getAlternativePhone()),
                normalizeEmail(contact.getEmail()),
                cleanOptional(contact.getAddress()),
                cleanOptional(contact.getDescription())
        );

        return contactRepository.save(newContact);
    }

    // Get all contacts
    @Override
    @Transactional(readOnly = true)
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    // Get contact by ID
    @Override
    @Transactional(readOnly = true)
    public Contact getContactById(Long contactId) {

        return contactRepository.findById(contactId)
                .orElseThrow(() ->
                        new ContactNotFoundException(contactId)
                );
    }

    // Update contact
    @Override
    public Contact updateContact(Long contactId, Contact contact) {

        Contact existingContact = getContactById(contactId);

        String phoneNumber = requireNonBlank(
                contact.getPhoneNumber(), "Phone number"
        );

        String normalizedPhone = normalizePhone(phoneNumber);

        if (contactRepository.existsByPhoneNumberAndContactIdNot(
                normalizedPhone, contactId)) {

            throw new DuplicatePhoneException(normalizedPhone);
        }

        existingContact.updateDetails(
                requireNonBlank(contact.getFirstName(), "First name"),
                cleanOptional(contact.getLastName()),
                normalizedPhone,
                normalizeOptionalPhone(contact.getAlternativePhone()),
                normalizeEmail(contact.getEmail()),
                cleanOptional(contact.getAddress()),
                cleanOptional(contact.getDescription())
        );

        return contactRepository.save(existingContact);
    }

    // Delete contact
    @Override
    public void deleteContact(Long contactId) {

        Contact contact = getContactById(contactId);

        contactRepository.delete(contact);
    }

    // Search contacts
    @Override
    @Transactional(readOnly = true)
    public List<Contact> searchContacts(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty."
            );
        }

        String searchKeyword = keyword.trim();

        return contactRepository.searchContacts(
                searchKeyword,
                normalizePhone(searchKeyword)
        );
    }

    // Helper methods

    private String requireNonBlank(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        return value.trim();
    }

    private String cleanOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeEmail(String email) {

        String cleaned = cleanOptional(email);

        return cleaned == null ? null : cleaned.toLowerCase();
    }

    private String normalizePhone(String phoneNumber) {

        return phoneNumber.replaceAll("[\\s()\\-]", "");
    }

    private String normalizeOptionalPhone(String phoneNumber) {

        String cleaned = cleanOptional(phoneNumber);

        if (cleaned == null) {
            return null;
        }

        return normalizePhone(cleaned);
    }
}
