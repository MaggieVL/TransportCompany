package org.example.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.DriverDto;
import org.example.dto.DriverResponseDto;
import org.example.entity.Driver;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DriverMapper {

    public static Driver toEntity(DriverDto dto) {
        Driver driver = new Driver();

        driver.setFirstName(dto.getFirstName());
        driver.setLastName(dto.getLastName());
        driver.setPhoneNumber(dto.getPhoneNumber());
        driver.setSalary(dto.getSalary());

        return driver;
    }

    public static DriverDto toDto(Driver driver) {
        return DriverDto.builder()
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .phoneNumber(driver.getPhoneNumber())
                .salary(driver.getSalary())
                .qualificationIds(QualificationMapper.toIds(driver.getQualifications()))
                .build();
    }

    public static DriverResponseDto toResponseDto(Driver driver) {
        return new DriverResponseDto(
                driver.getId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhoneNumber(),
                driver.getSalary(),
                driver.getTransportCompany().getId(),
                driver.getTransportCompany().getName(),
                QualificationMapper.toResponseDtos(driver.getQualifications())
        );
    }
}