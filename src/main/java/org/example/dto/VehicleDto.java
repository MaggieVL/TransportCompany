package org.example.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import org.example.validator.ValidVehicleCapacity;
import org.example.validator.VehicleCapacity;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@ValidVehicleCapacity
public class VehicleDto implements VehicleCapacity {

    @NotBlank(message = "Vehicle number cannot be blank!")
    @Size(max = 10, message = "Vehicle number must not exceed 10 characters!")
    @Pattern(regexp = "^[A-Z0-9]+$",
            message = "Vehicle number must contain only uppercase Latin letters and digits!")
    private String vehicleNumber;

    @NotNull(message = "Vehicle type ID cannot be null!")
    @Positive(message = "Vehicle type ID must be positive!")
    private Long vehicleTypeId;

    @NotNull(message = "Load capacity cannot be null!")
    @DecimalMin(value = "0.00", message = "Load capacity cannot be negative!")
    @Digits(integer = 8, fraction = 2,
            message = "Load capacity must have up to 8 integer and 2 decimal digits!")
    private BigDecimal loadCapacity;

    @NotNull(message = "Passenger capacity cannot be null!")
    @PositiveOrZero(message = "Passenger capacity cannot be negative!")
    private Integer passengerCapacity;
}