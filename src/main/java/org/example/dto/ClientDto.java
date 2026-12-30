package org.example.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
public class ClientDto extends PersonDto {

    @NotBlank(message = "Email cannot be blank!")
    @Size(max = 100, message = "Email must not exceed 100 characters!")
    @Email(message = "Email must be valid!")
    private String email;
}
