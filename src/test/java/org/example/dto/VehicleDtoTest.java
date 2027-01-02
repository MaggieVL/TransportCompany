package org.example.dto;

import jakarta.validation.ConstraintViolationException;
import org.example.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleDtoTest {

    @Test
    public void givenValidVehicleDto_whenValidate_thenNoViolations() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        assertDoesNotThrow(() -> ValidationUtil.validate(dto));

        assertEquals("CA1234AB", dto.getVehicleNumber());
        assertEquals(4L, dto.getVehicleTypeId());
        assertEquals(new BigDecimal("500.00"), dto.getLoadCapacity());
        assertEquals(4, dto.getPassengerCapacity());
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
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> ValidationUtil.validate(dto)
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
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> ValidationUtil.validate(dto)
        );

        assertEquals(2, exception.getConstraintViolations().size());

        Set<String> expectedMessages = Set.of(
                "Vehicle number cannot be blank!",
                "Vehicle number must contain only uppercase Latin letters and digits!"
        );

        Set<String> actualMessages = new HashSet<>();

        exception.getConstraintViolations().forEach(
                violation -> actualMessages.add(violation.getMessage()));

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
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> ValidationUtil.validate(dto)
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals(expectedMessage,
                exception.getConstraintViolations().iterator().next().getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            ", Load capacity cannot be null!",
            "-0.01, Load capacity cannot be negative!",
            "100000000.00, Load capacity must have up to 8 integer and 2 decimal digits!",
            "500.001, Load capacity must have up to 8 integer and 2 decimal digits!"
    })
    public void givenInvalidLoadCapacity_whenValidate_thenConstraintViolationException(
            BigDecimal loadCapacity, String expectedMessage) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(loadCapacity)
                .passengerCapacity(4)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> ValidationUtil.validate(dto)
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals(expectedMessage,
                exception.getConstraintViolations().iterator().next().getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            ", Passenger capacity cannot be null!",
            "-1, Passenger capacity cannot be negative!"
    })
    public void givenInvalidPassengerCapacity_whenValidate_thenConstraintViolationException(
            Integer passengerCapacity, String expectedMessage) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(passengerCapacity)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> ValidationUtil.validate(dto)
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals(expectedMessage,
                exception.getConstraintViolations().iterator().next().getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "0.00, 4",
            "500.00, 0",
            "99999999.99, 2"
    })
    public void givenValidCapacityBoundaries_whenValidate_thenNoViolations(
            BigDecimal loadCapacity, Integer passengerCapacity) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(loadCapacity)
                .passengerCapacity(passengerCapacity)
                .build();

        assertDoesNotThrow(() -> ValidationUtil.validate(dto));

        assertEquals(loadCapacity, dto.getLoadCapacity());
        assertEquals(passengerCapacity, dto.getPassengerCapacity());
    }
}