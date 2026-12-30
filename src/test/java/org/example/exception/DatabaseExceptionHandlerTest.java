package org.example.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.hibernate.exception.ConstraintViolationException;

import jakarta.persistence.PersistenceException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseExceptionHandlerTest {

    @ParameterizedTest
    @CsvSource({
            "uq_transport_company_name, Transport company with this name already exists!",
            "uq_transport_company_phone_number, Transport company with this phone number already exists!",
            "uq_transport_company_email, Transport company with this email already exists!",
            "uq_person_phone_number, Person with this phone number already exists!",
            "uq_client_email, Client with this email already exists!",
            "uq_qualification_name, Qualification with this name already exists!",
            "uq_vehicle_vehicle_number, Vehicle with this registration number already exists!",
            "uq_vehicle_type_name, Vehicle type with this name already exists!"
    })
    public void givenKnownUniqueConstraint_whenHandle_thenReturnsIllegalArgumentException(
            String constraintName, String expectedMessage) {
        ConstraintViolationException exception = new ConstraintViolationException(
                "Unique constraint violation",
                new SQLException(),
                constraintName
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);
        assertInstanceOf(IllegalArgumentException.class, result);
        assertEquals(expectedMessage, result.getMessage());
        assertSame(exception, result.getCause());
    }

    @Test
    public void givenUppercaseConstraintNameWithH2Suffix_whenHandle_thenReturnsIllegalArgumentException() {
        ConstraintViolationException exception = new ConstraintViolationException(
                "Unique constraint violation",
                new SQLException(),
                "PUBLIC.UQ_TRANSPORT_COMPANY_EMAIL_INDEX_1"
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertInstanceOf(IllegalArgumentException.class, result);
        assertEquals("Transport company with this email already exists!", result.getMessage());
        assertSame(exception, result.getCause());
    }

    @Test
    public void givenConstraintNameWithTablePrefix_whenHandle_thenReturnsIllegalArgumentException() {
        ConstraintViolationException exception = new ConstraintViolationException(
                "Unique constraint violation",
                new SQLException(),
                "transport_company.uq_transport_company_phone_number"
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertInstanceOf(IllegalArgumentException.class, result);
        assertEquals("Transport company with this phone number already exists!", result.getMessage());
        assertSame(exception, result.getCause());
    }

    @Test
    public void givenNestedConstraintViolationException_whenHandle_thenReturnsIllegalArgumentException() {
        ConstraintViolationException constraintViolationException =
                new ConstraintViolationException(
                        "Unique constraint violation",
                        new SQLException(),
                        "uq_client_email"
                );

        PersistenceException exception = new PersistenceException(
                "Error saving client",
                constraintViolationException
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertInstanceOf(IllegalArgumentException.class, result);
        assertEquals("Client with this email already exists!", result.getMessage());
        assertSame(exception, result.getCause());
    }

    @Test
    public void givenNullConstraintName_whenHandle_thenReturnsOriginalException() {
        ConstraintViolationException exception = new ConstraintViolationException(
                "Constraint violation",
                new SQLException(),
                (String) null
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertSame(exception, result);
    }

    @Test
    public void givenUnknownConstraintName_whenHandle_thenReturnsOriginalException() {
        ConstraintViolationException exception = new ConstraintViolationException(
                "Unknown constraint violation",
                new SQLException(),
                "uq_unknown_constraint"
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertSame(exception, result);
    }

    @Test
    public void givenPersistenceExceptionWithoutConstraintViolation_whenHandle_thenReturnsOriginalException() {
        PersistenceException exception = new PersistenceException(
                "Database connection error"
        );

        RuntimeException result = DatabaseExceptionHandler.handle(exception);

        assertSame(exception, result);
    }
}
