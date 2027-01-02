package org.example.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

public class ValidVehicleCapacityValidator
        implements ConstraintValidator<ValidVehicleCapacity, VehicleCapacity> {

    @Override
    public boolean isValid(VehicleCapacity vehicleCapacity,
                           ConstraintValidatorContext context) {

        if (vehicleCapacity == null) {
            return true;
        }

        BigDecimal loadCapacity = vehicleCapacity.getLoadCapacity();
        Integer passengerCapacity = vehicleCapacity.getPassengerCapacity();

        if (loadCapacity == null || passengerCapacity == null) {
            return true;
        }

        return loadCapacity.compareTo(BigDecimal.ZERO) != 0
                || passengerCapacity != 0;
    }
}