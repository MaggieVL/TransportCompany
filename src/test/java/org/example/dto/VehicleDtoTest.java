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

import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

class VehicleDtoTest {

    @Test
    public void givenValidVehicleDto_whenValidate_thenNoViolations() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .build();

        assertDoesNotThrow(new Executable() {
            @Override
            public void execute() {
                ValidationUtil.validate(dto);
            }
        });

        assertEquals("CA1234AB", dto.getVehicleNumber());
        assertEquals(4L, dto.getVehicleTypeId());
    }

    @ParameterizedTest
    @CsvSource({
            ", Vehicle number cannot be blank!",
            "CA123456789, Vehicle number must not exceed 10 characters!",
            "ca1234ab, Vehicle number must contain only uppercase Latin letters and digits!",
            "CA-1234-AB, Vehicle number must contain only uppercase Latin letters and digits!",
            "CA 1234 AB, Vehicle number must contain only uppercase Latin letters and digits!"
    })
    public void givenInvalidVehicleNumber_whenValidate_thenConstraintViolationException(
            String vehicleNumber, String expectedMessage) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicleNumber)
                .vehicleTypeId(4L)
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

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    public void givenBlankVehicleNumber_whenValidate_thenTwoConstraintViolations(
            String vehicleNumber) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicleNumber)
                .vehicleTypeId(4L)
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

        assertEquals(2, exception.getConstraintViolations().size());

        Set<String> actualMessages = new HashSet<>();

        for (ConstraintViolation<?> violation : exception.getConstraintViolations()) {
            actualMessages.add(violation.getMessage());
        }

        Set<String> expectedMessages = Set.of(
                "Vehicle number cannot be blank!",
                "Vehicle number must contain only uppercase Latin letters and digits!"
        );

        assertEquals(expectedMessages, actualMessages);
    }

    @ParameterizedTest
    @CsvSource({
            ", Vehicle type ID cannot be null!",
            "0, Vehicle type ID must be positive!",
            "-1, Vehicle type ID must be positive!"
    })
    public void givenInvalidVehicleTypeId_whenValidate_thenConstraintViolationException(
            Long vehicleTypeId, String expectedMessage) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleTypeId)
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