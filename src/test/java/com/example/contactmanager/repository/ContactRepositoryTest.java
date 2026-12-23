
package com.example.contactmanager.repository;

import com.example.contactmanager.model.Contact;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    // Test 1: Save a contact
    @Test
    void saveContact_shouldPersistContact() {

        Contact contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                "ali@example.com",
                "Tehran",
                "Friend"
        );

        Contact savedContact = contactRepository.save(contact);

        assertNotNull(savedContact.getContactId());
        assertEquals("Ali", savedContact.getFirstName());
        assertEquals("09123456789", savedContact.getPhoneNumber());
    }

    // Test 2: Find contact by ID
    @Test
    void findById_shouldReturnContact() {

        Contact contact = new Contact(
                "Reza",
                "Ahmadi",
                "09351234567",
                null,
                null,
                null,
                null
        );

        Contact savedContact = contactRepository.save(contact);

        Contact foundContact = contactRepository
                .findById(savedContact.getContactId())
                .orElseThrow();

        assertEquals("Reza", foundContact.getFirstName());
    }

    // Test 3: Check existing phone number
    @Test
    void existsByPhoneNumber_shouldReturnTrue() {

        Contact contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        contactRepository.save(contact);

        boolean exists = contactRepository
                .existsByPhoneNumber("09123456789");

        assertTrue(exists);
    }

    // Test 4: Prevent duplicate phone number
    @Test
    void saveContact_shouldRejectDuplicatePhoneNumber() {

        Contact firstContact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        Contact secondContact = new Contact(
                "Reza",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        contactRepository.saveAndFlush(firstContact);

        assertThrows(
                RuntimeException.class,
                () -> contactRepository.saveAndFlush(secondContact)
        );
    }

    // Test 5: Check duplicate number excluding current contact
    @Test
    void existsByPhoneNumberAndContactIdNot_shouldFindOtherContact() {

        Contact firstContact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        Contact secondContact = new Contact(
                "Reza",
                "Ahmadi",
                "09351234567",
                null,
                null,
                null,
                null
        );

        Contact savedFirst = contactRepository.save(firstContact);
        contactRepository.save(secondContact);

        boolean result = contactRepository
                .existsByPhoneNumberAndContactIdNot(
                        "09351234567",
                        savedFirst.getContactId()
                );

        assertTrue(result);
    }

    // Test 6: Search contact by first name
    @Test
    void searchContacts_shouldFindByFirstName() {

        Contact contact = new Contact(
                "Mohammad",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        contactRepository.save(contact);

        List<Contact> results =
                contactRepository.searchContacts(
                        "Moh",
                        "Moh"
                );

        assertEquals(1, results.size());
        assertEquals("Mohammad", results.get(0).getFirstName());
    }

    // Test 7: Search contact by last name
    @Test
    void searchContacts_shouldFindByLastName() {

        Contact contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        contactRepository.save(contact);

        List<Contact> results =
                contactRepository.searchContacts(
                        "Ahmadi",
                        "Ahmadi"
                );

        assertEquals(1, results.size());
        assertEquals("Ahmadi", results.get(0).getLastName());
    }

    // Test 8: Search contact by phone number
    @Test
    void searchContacts_shouldFindByPhoneNumber() {

        Contact contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        contactRepository.save(contact);

        List<Contact> results =
                contactRepository.searchContacts(
                        "0912",
                        "0912"
                );

        assertEquals(1, results.size());
        assertEquals("09123456789", results.get(0).getPhoneNumber());
    }

    // Test 9: Return all contacts
    @Test
    void findAll_shouldReturnAllContacts() {

        contactRepository.save(
                new Contact(
                        "Ali", "Ahmadi", "09111111111",
                        null, null, null, null
                )
        );

        contactRepository.save(
                new Contact(
                        "Reza", "Mohammadi", "09222222222",
                        null, null, null, null
                )
        );

        List<Contact> contacts = contactRepository.findAll();

        assertEquals(2, contacts.size());
    }

    // Test 10: Delete contact
    @Test
    void deleteContact_shouldRemoveContact() {

        Contact contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );

        Contact savedContact = contactRepository.save(contact);

        Long contactId = savedContact.getContactId();

        contactRepository.deleteById(contactId);

        assertFalse(contactRepository.existsById(contactId));
    }
}
