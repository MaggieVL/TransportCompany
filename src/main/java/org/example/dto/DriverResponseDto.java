package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@AllArgsConstructor
@ToString
public class DriverResponseDto {

    private final long id;
    private final String firstName;
    private final String lastName;
    private final String phoneNumber;
    private final BigDecimal salary;
    private final long transportCompanyId;
    private final String transportCompanyName;
    private final Set<QualificationResponseDto> qualifications;
}