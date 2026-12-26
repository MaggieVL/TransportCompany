package org.example.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.example.entity.Trip;

public class ValidTripDatesValidator implements ConstraintValidator<ValidTripDates, Trip> {

    @Override
    public boolean isValid(Trip trip, ConstraintValidatorContext context) {
        if (trip == null || trip.getStartDate() == null || trip.getEndDate() == null) {
            return true;
        }

        return trip.getEndDate().isAfter(trip.getStartDate());
    }
}