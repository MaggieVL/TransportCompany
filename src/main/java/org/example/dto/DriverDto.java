package org.example.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
public class DriverDto extends PersonDto {

    @NotNull(message = "Salary cannot be null!")
    @DecimalMin(value = "500.00", inclusive = true,
            message = "Salary must be greater than or equal to 500.00!")
    @Digits(integer = 8, fraction = 2,
            message = "Salary must have at most 8 integer digits and 2 decimal places!")
    private BigDecimal salary;

    @NotEmpty(message = "Driver must have at least one qualification!")
    private Set<
            @NotNull(message = "Qualification ID cannot be null!")
            @Positive(message = "Qualification ID must be positive!")
                    Long> qualificationIds;
}