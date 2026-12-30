package org.example.exception;

import jakarta.persistence.PersistenceException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Locale;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DatabaseExceptionHandler {

    public static RuntimeException handle(PersistenceException exception) {
        Throwable cause = exception;

        while (cause != null && !(cause instanceof ConstraintViolationException)) {
            cause = cause.getCause();
        }

        if (cause instanceof ConstraintViolationException constraintViolationException) {
            String constraintName = constraintViolationException.getConstraintName();

            if (constraintName == null) {
                return exception;
            }

            constraintName = constraintName.toLowerCase(Locale.ROOT);

            if (constraintName.contains("uq_transport_company_name")) {
                return new IllegalArgumentException(
                        "Transport company with this name already exists!", exception);
            }

            if (constraintName.contains("uq_transport_company_phone_number")) {
                return new IllegalArgumentException(
                        "Transport company with this phone number already exists!", exception);
            }

            if (constraintName.contains("uq_transport_company_email")) {
                return new IllegalArgumentException(
                        "Transport company with this email already exists!", exception);
            }

            if (constraintName.contains("uq_person_phone_number")) {
                return new IllegalArgumentException(
                        "Person with this phone number already exists!", exception);
            }

            if (constraintName.contains("uq_client_email")) {
                return new IllegalArgumentException(
                        "Client with this email already exists!", exception);
            }

            if (constraintName.contains("uq_qualification_name")) {
                return new IllegalArgumentException(
                        "Qualification with this name already exists!", exception);
            }

            if (constraintName.contains("uq_vehicle_vehicle_number")) {
                return new IllegalArgumentException(
                        "Vehicle with this registration number already exists!", exception);
            }

            if (constraintName.contains("uq_vehicle_type_name")) {
                return new IllegalArgumentException(
                        "Vehicle type with this name already exists!", exception);
            }
        }

        return exception;
    }
}