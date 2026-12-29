package org.example.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.example.dto.TransportCompanyDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilTest {

    @Test
    public void givenValidDto_whenValidate_thenDoesNotThrowException() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "office@express.com"
        );

        assertDoesNotThrow(new Executable() {
            @Override
            public void execute() {
                ValidationUtil.validate(dto);
            }
        });
    }

    @Test
    public void givenDtoWithInvalidEmail_whenValidate_thenThrowsConstraintViolationException() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "invalid-email"
        );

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
        assertEquals("Invalid email format!",
                exception.getConstraintViolations().iterator().next().getMessage());
    }

    @Test
    public void givenDtoWithMultipleViolations_whenValidate_thenThrowsExceptionWithAllViolations() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "express Transport",
                "12 Vitosha Blvd, Sofia",
                "123",
                "invalid-email"
        );

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ValidationUtil.validate(dto);
                    }
                }
        );

        assertEquals(3, exception.getConstraintViolations().size());

        Set<String> messages = exception.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());

        Set<String> expectedMessages = Set.of(
                "Company name must start with an uppercase Latin letter or a digit!",
                "Phone number must start with + and contain 7 to 15 digits!",
                "Invalid email format!"
        );

        assertEquals(expectedMessages, messages);
    }

    @Test
    public void givenNullObject_whenValidate_thenThrowsIllegalArgumentException() {
        TransportCompanyDto dto = null;

        assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ValidationUtil.validate(dto);
                    }
                }
        );
    }

}
