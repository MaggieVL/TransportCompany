package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
        name = "person",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_person_phone_number",
                        columnNames = "phone_number"
                )
        }
)
@Getter
@Setter
@ToString
@Inheritance(strategy = InheritanceType.JOINED)
public class Person extends BaseEntity {

    @Column(name = "first_name", nullable = false, length = 50)
    @NotBlank(message = "First name cannot be blank!")
    @Size(max = 50, message = "First name must not exceed 50 characters!")
    @Pattern(regexp = "^[A-Z][a-z]*(-[A-Z][a-z]*)?$",
            message = "First name must start with an uppercase letter and may contain only one hyphen!")
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    @NotBlank(message = "Last name cannot be blank!")
    @Size(max = 50, message = "Last name must not exceed 50 characters!")
    @Pattern(regexp = "^[A-Z][a-z]*(-[A-Z][a-z]*)?$",
            message = "Last name must start with an uppercase letter and may contain only one hyphen!")
    private String lastName;

    @Column(name = "phone_number", nullable = false, length = 20)
    @NotBlank(message = "Phone number cannot be blank!")
    @Pattern(regexp = "^\\+[1-9][0-9]{6,14}$",
            message = "Phone number must start with + and contain 7 to 15 digits!")
    private String phoneNumber;
}
