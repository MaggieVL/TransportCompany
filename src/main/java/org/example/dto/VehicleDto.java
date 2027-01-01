package org.example.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class VehicleDto {

    @NotBlank(message = "Vehicle number cannot be blank!")
    @Size(max = 10, message = "Vehicle number must not exceed 10 characters!")
    @Pattern(regexp = "^[A-Z0-9]+$",
            message = "Vehicle number must contain only uppercase Latin letters and digits!")
    private String vehicleNumber;

    @NotNull(message = "Vehicle type ID cannot be null!")
    @Positive(message = "Vehicle type ID must be positive!")
    private Long vehicleTypeId;
}