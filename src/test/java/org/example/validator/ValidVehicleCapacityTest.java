package org.example.validator;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import org.example.entity.Vehicle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.example.dto.VehicleDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidVehicleCapacityTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @ParameterizedTest
    @CsvSource({
            "500.00, 4, 0",
            "500.00, 0, 0",
            "0.00, 4, 0",
            "0.00, 0, 1"
    })
    public void givenVehicleCapacities_whenValidate_thenExpectedViolationCount(
            BigDecimal loadCapacity,
            Integer passengerCapacity,
            long expectedViolationCount) {

        Vehicle vehicle = new Vehicle();
        vehicle.setLoadCapacity(loadCapacity);
        vehicle.setPassengerCapacity(passengerCapacity);

        long actualViolationCount = validator.validate(vehicle).stream()
                .filter(violation -> violation.getConstraintDescriptor()
                        .getAnnotation() instanceof ValidVehicleCapacity)
                .count();

        assertEquals(expectedViolationCount, actualViolationCount);
    }

    @ParameterizedTest
    @CsvSource({
            "500.00, 4, 0",
            "500.00, 0, 0",
            "0.00, 4, 0",
            "0.00, 0, 1"
    })
    public void givenVehicleDtoCapacities_whenValidate_thenExpectedViolationCount(
            BigDecimal loadCapacity,
            Integer passengerCapacity,
            long expectedViolationCount) {

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB1234AB")
                .vehicleTypeId(1L)
                .loadCapacity(loadCapacity)
                .passengerCapacity(passengerCapacity)
                .build();

        long actualViolationCount = validator.validate(dto).stream()
                .filter(violation -> violation.getConstraintDescriptor()
                        .getAnnotation() instanceof ValidVehicleCapacity)
                .count();

        assertEquals(expectedViolationCount, actualViolationCount);
    }

    @Test
    public void givenNullObject_whenIsValid_thenReturnTrue() {
        ValidVehicleCapacityValidator capacityValidator =
                new ValidVehicleCapacityValidator();

        assertTrue(capacityValidator.isValid(null, null));
    }

    @ParameterizedTest
    @CsvSource({
            ", 4",
            "500.00,",
            ","
    })
    public void givenNullCapacities_whenIsValid_thenReturnTrue(
            BigDecimal loadCapacity,
            Integer passengerCapacity) {

        ValidVehicleCapacityValidator capacityValidator =
                new ValidVehicleCapacityValidator();

        Vehicle vehicle = new Vehicle();
        vehicle.setLoadCapacity(loadCapacity);
        vehicle.setPassengerCapacity(passengerCapacity);

        assertTrue(capacityValidator.isValid(vehicle, null));
    }


}