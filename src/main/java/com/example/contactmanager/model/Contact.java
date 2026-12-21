package com.example.contactmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(
        name = "contacts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_contacts_phone_number",
                        columnNames = "phone_number"
                )
        }
)
public class Contact {

    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long contactId;

    // First Name (Required)
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    // Last Name (Optional)
    @Size(max = 100)
    @Column(name = "last_name", length = 100)
    private String lastName;

    // Phone Number (Required)
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^\\+?[0-9()\\s-]{7,24}$",
            message = "Phone number contains invalid characters"
    )
    @Column(name = "phone_number", nullable = false, length = 25)
    private String phoneNumber;

    // Alternative Phone (Optional)
    @Pattern(
            regexp = "^$|^\\+?[0-9()\\s-]{7,24}$",
            message = "Alternative phone contains invalid characters"
    )
    @Column(name = "alternative_phone", length = 25)
    private String alternativePhone;

    // Email (Optional)
    @Email(message = "Email format is invalid")
    @Size(max = 254)
    @Column(name = "email", length = 254)
    private String email;

    // Address (Optional)
    @Size(max = 500)
    @Column(name = "address", length = 500)
    private String address;

    // Description (Optional)
    @Size(max = 2000)
    @Column(name = "description", length = 2000)
    private String description;

    // JPA requires a no-argument constructor
    protected Contact() {
    }

    // Constructor
    public Contact(
            String firstName,
            String lastName,
            String phoneNumber,
            String alternativePhone,
            String email,
            String address,
            String description
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.alternativePhone = alternativePhone;
        this.email = email;
        this.address = address;
        this.description = description;
    }

    // Update contact information
    public void updateDetails(
            String firstName,
            String lastName,
            String phoneNumber,
            String alternativePhone,
            String email,
            String address,
            String description
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.alternativePhone = alternativePhone;
        this.email = email;
        this.address = address;
        this.description = description;
    }

    // Getters

    public Long getContactId() {
        return contactId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAlternativePhone() {
        return alternativePhone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getDescription() {
        return description;
    }
}
