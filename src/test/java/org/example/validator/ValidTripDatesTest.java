package org.example.validator;

import jakarta.validation.*;
import org.example.entity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidTripDatesTest {

    private List<String> validate(Trip trip) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(trip)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }

    @Test
    public void givenCompletedTrip_whenValidate_thenNoViolations() {
        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(LocalDateTime.of(2025, 5, 10, 8, 0))
                .endDate(LocalDateTime.of(2025, 5, 10, 14, 0))
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);
        assertEquals(0, messages.size());
    }

    @Test
    public void givenNullEndDate_whenValidate_thenConstraintViolation() {
        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(LocalDateTime.now().minusHours(3))
                .endDate(null)
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(1, messages.size());
        assertEquals("End date cannot be null!", messages.getFirst());
    }

    @Test
    public void givenEndDateBeforeStartDate_whenValidate_thenConstraintViolation() {
        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(LocalDateTime.of(2025, 5, 10, 14, 0))
                .endDate(LocalDateTime.of(2025, 5, 10, 8, 0))
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(1, messages.size());
        assertEquals("End date must be after start date!", messages.getFirst());
    }

    @Test
    public void givenEqualStartAndEndDates_whenValidate_thenConstraintViolation() {
        LocalDateTime date = LocalDateTime.of(2025, 5, 10, 8, 0);

        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(date)
                .endDate(date)
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(1, messages.size());
        assertEquals("End date must be after start date!", messages.getFirst());
    }

    @Test
    public void givenNullStartDate_whenValidate_thenConstraintViolation() {
        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(null)
                .endDate(LocalDateTime.of(2025, 5, 10, 14, 0))
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(1, messages.size());
        assertEquals("Start date cannot be null!", messages.getFirst());
    }

    @Test
    public void givenFutureStartAndEndDates_whenValidate_thenConstraintViolations() {
        LocalDateTime now = LocalDateTime.now();

        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(now.plusDays(1))
                .endDate(now.plusDays(2))
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(2, messages.size());
        assertTrue(messages.contains("Start date cannot be in the future!"));
        assertTrue(messages.contains("End date cannot be in the future!"));
    }

    @Test
    public void givenFutureEndDate_whenValidate_thenConstraintViolation() {
        LocalDateTime now = LocalDateTime.now();

        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(now.minusDays(1))
                .endDate(now.plusDays(1))
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(1, messages.size());
        assertEquals("End date cannot be in the future!", messages.getFirst());
    }

    @Test
    public void givenNullStartAndEndDates_whenValidate_thenConstraintViolations() {
        Trip trip = Trip.builder()
                .origin("Sofia")
                .destination("Varna")
                .startDate(null)
                .endDate(null)
                .transportCompany(new TransportCompany())
                .driver(new Driver())
                .vehicle(new Vehicle())
                .build();

        List<String> messages = validate(trip);

        assertEquals(2, messages.size());
        assertTrue(messages.contains("Start date cannot be null!"));
        assertTrue(messages.contains("End date cannot be null!"));
    }
}