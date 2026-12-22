
package com.example.contactmanager.repository;

import com.example.contactmanager.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Check whether a phone number already exists
    boolean existsByPhoneNumber(String phoneNumber);

    // Check duplicate phone number during editing,
    // excluding the current contact
    boolean existsByPhoneNumberAndContactIdNot(
            String phoneNumber,
            Long contactId
    );


    @Query("""
        SELECT c FROM Contact c
        WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(COALESCE(c.lastName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR c.phoneNumber LIKE CONCAT('%', :phoneKeyword, '%')
        """)
    List<Contact> searchContacts(
            @Param("keyword") String keyword,
            @Param("phoneKeyword") String phoneKeyword
    );


}
