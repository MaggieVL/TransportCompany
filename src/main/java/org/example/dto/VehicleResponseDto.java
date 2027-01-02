package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@ToString
public class VehicleResponseDto {
    private final long id;
    private final String vehicleNumber;
    private final long vehicleTypeId;
    private final String vehicleTypeName;
    private final long transportCompanyId;
    private final String transportCompanyName;
    private final long requiredQualificationId;
    private final String requiredQualificationName;
    private final BigDecimal loadCapacity;
    private final Integer passengerCapacity;
}