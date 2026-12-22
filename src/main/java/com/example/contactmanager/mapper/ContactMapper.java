
package com.example.contactmanager.mapper;

import com.example.contactmanager.dto.ContactDto;
import com.example.contactmanager.model.Contact;

import org.springframework.stereotype.Component;

@Component
public class ContactMapper {

    // Convert DTO to Entity
    public Contact toEntity(ContactDto dto) {

        return new Contact(
                dto.getFirstName(),
                dto.getLastName(),
                dto.getPhoneNumber(),
                dto.getAlternativePhone(),
                dto.getEmail(),
                dto.getAddress(),
                dto.getDescription()
        );
    }

    // Convert Entity to DTO
    public ContactDto toDto(Contact contact) {

        ContactDto dto = new ContactDto();

        dto.setFirstName(contact.getFirstName());
        dto.setLastName(contact.getLastName());
        dto.setPhoneNumber(contact.getPhoneNumber());
        dto.setAlternativePhone(contact.getAlternativePhone());
        dto.setEmail(contact.getEmail());
        dto.setAddress(contact.getAddress());
        dto.setDescription(contact.getDescription());

        return dto;
    }
}
