
package com.example.contactmanager.controller;

import com.example.contactmanager.dto.ContactDto;
import com.example.contactmanager.exception.ContactNotFoundException;
import com.example.contactmanager.exception.DuplicatePhoneException;
import com.example.contactmanager.mapper.ContactMapper;
import com.example.contactmanager.model.Contact;
import com.example.contactmanager.service.ContactService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/contacts")
public class ContactController {

    private final ContactService contactService;
    private final ContactMapper contactMapper;

    // Constructor Injection
    public ContactController(
            ContactService contactService,
            ContactMapper contactMapper
    ) {
        this.contactService = contactService;
        this.contactMapper = contactMapper;
    }

    // Display all contacts
    @GetMapping
    public String getAllContacts(Model model) {

        List<Contact> contacts = contactService.getAllContacts();

        model.addAttribute("contacts", contacts);

        return "contacts";
    }

    // Display add contact form
    @GetMapping("/new")
    public String showAddContactForm(Model model) {

        model.addAttribute("contact", new ContactDto());

        return "add-contact";
    }

    // Create a new contact
    @PostMapping
    public String createContact(
            @Valid @ModelAttribute("contact") ContactDto contactDto,
            BindingResult result,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            return "add-contact";
        }

        try {

            Contact contact = contactMapper.toEntity(contactDto);

            contactService.createContact(contact);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Contact added successfully!"
            );

            return "redirect:/contacts";

        } catch (DuplicatePhoneException exception) {

            result.rejectValue(
                    "phoneNumber",
                    "duplicate",
                    exception.getMessage()
            );

            return "add-contact";
        }
    }

    // Display contact details
    @GetMapping("/{contactId}")
    public String getContactDetails(
            @PathVariable Long contactId,
            Model model
    ) {

        Contact contact = contactService.getContactById(contactId);

        model.addAttribute("contact", contact);

        return "contact-details";
    }

    // Display edit contact form
    @GetMapping("/{contactId}/edit")
    public String showEditContactForm(
            @PathVariable Long contactId,
            Model model
    ) {

        Contact contact = contactService.getContactById(contactId);

        model.addAttribute(
                "contact",
                contactMapper.toDto(contact)
        );

        model.addAttribute("contactId", contactId);

        return "edit-contact";
    }

    // Update an existing contact
    @PostMapping("/{contactId}/edit")
    public String updateContact(
            @PathVariable Long contactId,
            @Valid @ModelAttribute("contact") ContactDto contactDto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {

            model.addAttribute("contactId", contactId);

            return "edit-contact";
        }

        try {

            Contact updatedContact = contactMapper.toEntity(contactDto);

            contactService.updateContact(
                    contactId,
                    updatedContact
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Contact updated successfully!"
            );

            return "redirect:/contacts";

        } catch (DuplicatePhoneException exception) {

            result.rejectValue(
                    "phoneNumber",
                    "duplicate",
                    exception.getMessage()
            );

            model.addAttribute("contactId", contactId);

            return "edit-contact";
        }
    }

    // Display delete confirmation page
    @GetMapping("/{contactId}/delete")
    public String showDeleteConfirmation(
            @PathVariable Long contactId,
            Model model
    ) {

        Contact contact = contactService.getContactById(contactId);

        model.addAttribute("contact", contact);

        return "delete-contact";
    }

    // Delete a contact
    @PostMapping("/{contactId}/delete")
    public String deleteContact(
            @PathVariable Long contactId,
            RedirectAttributes redirectAttributes
    ) {

        contactService.deleteContact(contactId);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Contact deleted successfully!"
        );

        return "redirect:/contacts";
    }

    // Search contacts
    @GetMapping("/search")
    public String searchContacts(
            @RequestParam(required = false) String keyword,
            Model model
    ) {

        model.addAttribute("keyword", keyword);

        if (keyword == null || keyword.isBlank()) {

            model.addAttribute("searchPerformed", false);
            model.addAttribute("contacts", List.of());

            return "search-contact";
        }

        List<Contact> results = contactService.searchContacts(keyword);

        model.addAttribute("contacts", results);
        model.addAttribute("searchPerformed", true);

        return "search-contact";
    }
}
