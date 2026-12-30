package org.example.dto;

import org.example.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientDtoTest {

    @Test
    public void givenValidClientDto_whenValidate_thenNoViolations() {
        ClientDto dto = ClientDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .email("ivan@example.com")
                .build();

        assertDoesNotThrow(new Executable() {
            @Override
            public void execute() {
                ValidationUtil.validate(dto);
            }
        });

        assertEquals("Ivan", dto.getFirstName());
        assertEquals("Ivanov", dto.getLastName());
        assertEquals("+359888123456", dto.getPhoneNumber());
        assertEquals("ivan@example.com", dto.getEmail());
    }

    @ParameterizedTest
    @CsvSource({
            "ivan, Ivanov, +359888123456, ivan@example.com, First name must start with an uppercase letter and may contain only one hyphen!",
            "Ivan, ivanov, +359888123456, ivan@example.com, Last name must start with an uppercase letter and may contain only one hyphen!",
            "Ivan, Ivanov, 0888123456, ivan@example.com, Phone number must start with + and contain 7 to 15 digits!",
            "Ivan, Ivanov, +359888123456, invalid-email, Email must be valid!"
    })
    public void givenInvalidClientDto_whenValidate_thenConstraintViolationException(
            String firstName, String lastName, String phoneNumber,
            String email, String expectedMessage) {

        ClientDto dto = ClientDto.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .email(email)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ValidationUtil.validate(dto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals(expectedMessage,
                exception.getConstraintViolations().iterator().next().getMessage());
    }
}
