package com.example.contactmanager.controller;

import com.example.contactmanager.mapper.ContactMapper;
import com.example.contactmanager.model.Contact;
import com.example.contactmanager.service.ContactService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;

import static org.springframework.restdocs.request.RequestDocumentation.formParameters;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;


@WebMvcTest(ContactController.class)
@AutoConfigureRestDocs(outputDir = "target/generated-snippets")
@Import(ContactMapper.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactService contactService;


    // Sample contact for tests
    private Contact createSampleContact() {
        return new Contact(
                "Ali",
                "Ahmadi",
                "09123456789",
                null,
                null,
                null,
                null
        );
    }


    // 1. Test displaying all contacts
    @Test
    void shouldDisplayContactsPage() throws Exception {

        when(contactService.getAllContacts())
                .thenReturn(List.of());

        mockMvc.perform(get("/contacts"))

                .andExpect(status().isOk())

                .andExpect(view().name("contacts"))

                .andExpect(model().attributeExists("contacts"))

                .andDo(document("contacts-list"));

        verify(contactService).getAllContacts();
    }


    // 2. Test creating a contact
    @Test
    void shouldCreateContact() throws Exception {

        when(contactService.createContact(any(Contact.class)))
                .thenReturn(createSampleContact());

        mockMvc.perform(post("/contacts")

                        .param("firstName", "Ali")
                        .param("lastName", "Ahmadi")
                        .param("phoneNumber", "09123456789")
                )

                .andExpect(status().is3xxRedirection())

                .andDo(document("create-contact",

                        formParameters(
                                parameterWithName("firstName")
                                        .description("Contact first name"),

                                parameterWithName("lastName")
                                        .description("Contact last name"),

                                parameterWithName("phoneNumber")
                                        .description("Contact phone number")
                        )
                ));

        verify(contactService).createContact(any(Contact.class));
    }


    // 3. Test updating a contact
    @Test
    void shouldUpdateContact() throws Exception {

        when(contactService.updateContact(
                eq(1L),
                any(Contact.class)
        )).thenReturn(createSampleContact());

        mockMvc.perform(post("/contacts/{contactId}/edit", 1L)

                        .param("firstName", "Ali")
                        .param("lastName", "Ahmadi")
                        .param("phoneNumber", "09123456789")
                )

                .andExpect(status().is3xxRedirection())

                .andDo(document("update-contact",

                        pathParameters(
                                parameterWithName("contactId")
                                        .description("Contact ID")
                        ),

                        formParameters(
                                parameterWithName("firstName")
                                        .description("Updated first name"),

                                parameterWithName("lastName")
                                        .description("Updated last name"),

                                parameterWithName("phoneNumber")
                                        .description("Updated phone number")
                        )
                ));

        verify(contactService).updateContact(
                eq(1L),
                any(Contact.class)
        );
    }


    // 4. Test deleting a contact
    @Test
    void shouldDeleteContact() throws Exception {

        mockMvc.perform(post("/contacts/{contactId}/delete", 1L))

                .andExpect(status().is3xxRedirection())

                .andDo(document("delete-contact",

                        pathParameters(
                                parameterWithName("contactId")
                                        .description("ID of the contact to delete")
                        )
                ));

        verify(contactService).deleteContact(1L);
    }

}