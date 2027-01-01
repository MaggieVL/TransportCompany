package org.example.dto;

import org.example.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.HashSet;

class DriverDtoTest {

    @Test
    public void givenValidDriverDto_whenValidate_thenNoViolations() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(Set.of(1L, 3L, 8L))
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
        assertEquals(new BigDecimal("2500.00"), dto.getSalary());
        assertEquals(Set.of(1L, 3L, 8L), dto.getQualificationIds());
    }

    @ParameterizedTest
    @CsvSource({
            "ivan, Ivanov, +359888123456, firstName",
            "Ivan, ivanov, +359888123456, lastName",
            "Ivan, Ivanov, 0888123456, phoneNumber"
    })
    public void givenInvalidPersonFields_whenValidate_thenConstraintViolationException(
            String firstName, String lastName, String phoneNumber, String expectedField) {

        DriverDto dto = DriverDto.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(Set.of(1L, 3L, 8L))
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

        assertEquals(expectedField,
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getPropertyPath()
                        .toString());
    }

    @Test
    public void givenNullSalary_whenValidate_thenConstraintViolationException() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(null)
                .qualificationIds(Set.of(1L, 3L, 8L))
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

        assertEquals("Salary cannot be null!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @Test
    public void givenSalaryBelowMinimum_whenValidate_thenConstraintViolationException() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("499.99"))
                .qualificationIds(Set.of(1L, 3L, 8L))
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

        assertEquals("Salary must be greater than or equal to 500.00!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"100000000.00", "2500.123"})
    public void givenInvalidSalaryDigits_whenValidate_thenConstraintViolationException(
            String salary) {

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal(salary))
                .qualificationIds(Set.of(1L, 3L, 8L))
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

        assertEquals("Salary must have at most 8 integer digits and 2 decimal places!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"500.00", "99999999.99"})
    public void givenBoundarySalaryValues_whenValidate_thenNoViolations(
            String salary) {

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal(salary))
                .qualificationIds(Set.of(1L, 3L, 8L))
                .build();

        assertDoesNotThrow(new Executable() {
            @Override
            public void execute() {
                ValidationUtil.validate(dto);
            }
        });

        assertEquals(new BigDecimal(salary), dto.getSalary());
    }

    @Test
    public void givenNullQualificationIds_whenValidate_thenConstraintViolationException() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(null)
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

        assertEquals("Driver must have at least one qualification!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @Test
    public void givenEmptyQualificationIds_whenValidate_thenConstraintViolationException() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(Set.of())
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

        assertEquals("Driver must have at least one qualification!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @Test
    public void givenNullQualificationIdElement_whenValidate_thenConstraintViolationException() {
        Set<Long> qualificationIds = new HashSet<>();
        qualificationIds.add(1L);
        qualificationIds.add(null);

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(qualificationIds)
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

        assertEquals("Qualification ID cannot be null!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    public void givenNonPositiveQualificationId_whenValidate_thenConstraintViolationException(
            long invalidQualificationId) {

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.00"))
                .qualificationIds(Set.of(1L, invalidQualificationId))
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

        assertEquals("Qualification ID must be positive!",
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getMessage());
    }
}