package org.example.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidVehicleCapacityValidator.class)
public @interface ValidVehicleCapacity {

    String message() default "Load capacity and passenger capacity cannot both be zero!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}