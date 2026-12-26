package org.example.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TransportCompanyDto {

    @NotBlank(message = "Company name cannot be blank!")
    @Size(max = 100, message = "Company name must not exceed 100 characters!")
    @Pattern(regexp = "^([A-Z0-9]).*",
            message = "Company name must start with an uppercase Latin letter or a digit!")
    private String name;

    @Size(max = 150, message = "Company address must not exceed 150 characters!")
    private String address;

    @NotBlank(message = "Phone number cannot be blank!")
    @Pattern(regexp = "^\\+[1-9][0-9]{6,14}$",
            message = "Phone number must start with + and contain 7 to 15 digits!")
    private String phoneNumber;

    @NotBlank(message = "Email cannot be blank!")
    @Size(max = 100, message = "Email must not exceed 100 characters!")
    @Email(message = "Invalid email format!")
    private String email;
}