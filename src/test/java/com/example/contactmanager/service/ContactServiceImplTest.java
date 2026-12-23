
package com.example.contactmanager.service;

import com.example.contactmanager.exception.ContactNotFoundException;
import com.example.contactmanager.exception.DuplicatePhoneException;
import com.example.contactmanager.model.Contact;
import com.example.contactmanager.repository.ContactRepository;
import com.example.contactmanager.service.impl.ContactServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceImplTest {

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactServiceImpl contactService;

    private Contact contact;

    @BeforeEach
    void setUp() {

        contact = new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                "ali@example.com",
                "Tehran",
                "Friend"
        );
    }

    // Test 1: Create a contact successfully
    @Test
    void createContact_shouldSaveContact() {

        when(contactRepository.existsByPhoneNumber(
                "09123456789"
        )).thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contact result = contactService.createContact(contact);

        assertNotNull(result);
        assertEquals("Ali", result.getFirstName());
        assertEquals("09123456789", result.getPhoneNumber());

        verify(contactRepository, times(1))
                .save(any(Contact.class));
    }

    // Test 2: Prevent duplicate phone numbers
    @Test
    void createContact_shouldThrowExceptionForDuplicatePhone() {

        when(contactRepository.existsByPhoneNumber(
                "09123456789"
        )).thenReturn(true);

        assertThrows(
                DuplicatePhoneException.class,
                () -> contactService.createContact(contact)
        );

        verify(contactRepository, never())
                .save(any(Contact.class));
    }

    // Test 3: Normalize contact information
    @Test
    void createContact_shouldNormalizeContactInformation() {

        Contact input = new Contact(
                " Ali ",
                " Ahmadi ",
                "0912-345-6789",
                null,
                " ALI@EXAMPLE.COM ",
                null,
                null
        );

        when(contactRepository.existsByPhoneNumber(
                "09123456789"
        )).thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contact result = contactService.createContact(input);

        assertEquals("Ali", result.getFirstName());
        assertEquals("Ahmadi", result.getLastName());
        assertEquals("09123456789", result.getPhoneNumber());
        assertEquals("ali@example.com", result.getEmail());
    }

    // Test 4: Find contact by ID
    @Test
    void getContactById_shouldReturnContact() {

        Long contactId = 1L;

        when(contactRepository.findById(contactId))
                .thenReturn(Optional.of(contact));

        Contact result = contactService.getContactById(contactId);

        assertNotNull(result);
        assertEquals("Ali", result.getFirstName());
    }

    // Test 5: Contact not found
    @Test
    void getContactById_shouldThrowExceptionWhenNotFound() {

        Long contactId = 100L;

        when(contactRepository.findById(contactId))
                .thenReturn(Optional.empty());

        assertThrows(
                ContactNotFoundException.class,
                () -> contactService.getContactById(contactId)
        );
    }

    // Test 6: Get all contacts
    @Test
    void getAllContacts_shouldReturnContactList() {

        when(contactRepository.findAll())
                .thenReturn(List.of(contact));

        List<Contact> result = contactService.getAllContacts();

        assertEquals(1, result.size());
        assertEquals("Ali", result.get(0).getFirstName());
    }

    // Test 7: Update contact successfully
    @Test
    void updateContact_shouldUpdateExistingContact() {

        Long contactId = 1L;

        Contact updatedInfo = new Contact(
                "Reza",
                "Ahmadi",
                "09351234567",
                null,
                "reza@example.com",
                "Shiraz",
                "Updated"
        );

        when(contactRepository.findById(contactId))
                .thenReturn(Optional.of(contact));

        when(contactRepository.existsByPhoneNumberAndContactIdNot(
                "09351234567",
                contactId
        )).thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contact result = contactService.updateContact(
                contactId,
                updatedInfo
        );

        assertEquals("Reza", result.getFirstName());
        assertEquals("09351234567", result.getPhoneNumber());

        verify(contactRepository).save(any(Contact.class));
    }

    // Test 8: Prevent duplicate phone during update
    @Test
    void updateContact_shouldThrowExceptionForDuplicatePhone() {

        Long contactId = 1L;

        when(contactRepository.findById(contactId))
                .thenReturn(Optional.of(contact));

        when(contactRepository.existsByPhoneNumberAndContactIdNot(
                "09351234567",
                contactId
        )).thenReturn(true);

        Contact updatedInfo = new Contact(
                "Reza",
                "Ahmadi",
                "09351234567",
                null,
                null,
                null,
                null
        );

        assertThrows(
                DuplicatePhoneException.class,
                () -> contactService.updateContact(contactId, updatedInfo)
        );

        verify(contactRepository, never())
                .save(any(Contact.class));
    }

    // Test 9: Delete contact
    @Test
    void deleteContact_shouldDeleteExistingContact() {

        Long contactId = 1L;

        when(contactRepository.findById(contactId))
                .thenReturn(Optional.of(contact));

        contactService.deleteContact(contactId);

        verify(contactRepository, times(1))
                .delete(contact);
    }

    // Test 10: Search contacts
    @Test
    void searchContacts_shouldReturnMatchingContacts() {

        when(contactRepository.searchContacts("Ali", "Ali"))
                .thenReturn(List.of(contact));

        List<Contact> result =
                contactService.searchContacts("Ali");

        assertEquals(1, result.size());
        assertEquals("Ali", result.get(0).getFirstName());
    }

    // Test 11: Reject empty search
    @Test
    void searchContacts_shouldRejectEmptyKeyword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.searchContacts(" ")
        );

        verify(contactRepository, never())
                .searchContacts(anyString(), anyString());
    }
}
