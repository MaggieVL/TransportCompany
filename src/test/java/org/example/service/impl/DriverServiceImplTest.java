package org.example.service.impl;

import org.example.configuration.BaseIntegrationTest;
import org.example.service.DriverService;

import jakarta.validation.ConstraintViolationException;
import org.example.dto.DriverDto;
import org.example.dto.DriverResponseDto;
import org.example.dto.QualificationResponseDto;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import jakarta.persistence.PersistenceException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.example.entity.Driver;
import java.util.List;
import org.example.entity.Trip;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;
import org.hibernate.Session;

class DriverServiceImplTest extends BaseIntegrationTest {

    private final DriverService driverService = new DriverServiceImpl();

    @Test
    public void givenValidDriverDto_whenCreateDriver_thenDriverIsCreated() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        DriverResponseDto result = driverService.createDriver(company.getId(), dto);

        assertNotNull(result.getId());
        assertEquals(dto.getFirstName(), result.getFirstName());
        assertEquals(dto.getLastName(), result.getLastName());
        assertEquals(dto.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(dto.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());
        assertEquals(1, result.getQualifications().size());

        QualificationResponseDto qualification =
                result.getQualifications().iterator().next();

        assertEquals(categoryB.getId(), qualification.getId());
        assertEquals(categoryB.getName(), qualification.getName());
    }

    @Test
    public void givenMultipleQualifications_whenCreateDriver_thenAllQualificationsAreSaved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(
                        categoryB.getId(), categoryC.getId(), hazmat.getId()))
                .build();

        DriverResponseDto result = driverService.createDriver(company.getId(), dto);

        DriverResponseDto savedDriver = driverService.getDriverById(result.getId());

        assertEquals(3, savedDriver.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, savedDriver.getQualifications());
    }

    @Test
    public void givenInvalidFirstName_whenCreateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        DriverDto dto = DriverDto.builder()
                .firstName("")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("firstName")));

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenInvalidSalary_whenCreateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("499.99"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("salary")));

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenEmptyQualificationIds_whenCreateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of())
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("qualificationIds")));

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenNullQualificationIds_whenCreateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(null)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("qualificationIds")));

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenNoDrivingCategory_whenCreateDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(hazmat.getId(), flammable.getId()))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertEquals("Driver must have at least one driving category!",
                exception.getMessage());

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenCreateDriver_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.createDriver(nonExistingCompanyId, dto)
        );

        assertEquals(
                "Transport company with id " + nonExistingCompanyId + " does not exist!",
                exception.getMessage()
        );

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenExistingAndMissingQualificationIds_whenCreateDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        long nonExistingQualificationId = 999L;

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(categoryB.getId(), nonExistingQualificationId))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        assertEquals(
                "Unknown qualification IDs: [" + nonExistingQualificationId + "]",
                exception.getMessage()
        );

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenDuplicatePhoneNumber_whenCreateDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver existingDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber(existingDriver.getPhoneNumber())
                .salary(new BigDecimal("2800.00"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        assertThrows(
                IllegalArgumentException.class,
                () -> driverService.createDriver(company.getId(), dto)
        );

        List<DriverResponseDto> drivers = driverService.getAllDrivers();

        assertEquals(1, drivers.size());
        assertEquals(existingDriver.getId(), drivers.get(0).getId());
        assertEquals(existingDriver.getPhoneNumber(), drivers.get(0).getPhoneNumber());
    }

    @Test
    public void givenExistingDriverId_whenGetDriverById_thenReturnDriverResponseDto() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(), hazmat.getId()));

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getId(), result.getId());
        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    @Test
    public void givenNonExistingDriverId_whenGetDriverById_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.getDriverById(nonExistingDriverId)
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenTwoDrivers_whenGetAllDrivers_thenReturnAllDriverResponseDtos() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        Driver firstDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        Driver secondDriver = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"),
                company.getId(), Set.of(categoryC.getId()));

        List<DriverResponseDto> drivers = driverService.getAllDrivers();

        assertEquals(2, drivers.size());

        DriverResponseDto firstResult = drivers.stream()
                .filter(dto -> dto.getId() == firstDriver.getId())
                .findFirst()
                .orElseThrow();

        DriverResponseDto secondResult = drivers.stream()
                .filter(dto -> dto.getId() == secondDriver.getId())
                .findFirst()
                .orElseThrow();

        assertEquals(firstDriver.getId(), firstResult.getId());
        assertEquals(firstDriver.getFirstName(), firstResult.getFirstName());
        assertEquals(firstDriver.getLastName(), firstResult.getLastName());
        assertEquals(firstDriver.getPhoneNumber(), firstResult.getPhoneNumber());
        assertEquals(firstDriver.getSalary(), firstResult.getSalary());
        assertEquals(company.getId(), firstResult.getTransportCompanyId());
        assertEquals(company.getName(), firstResult.getTransportCompanyName());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                firstResult.getQualifications()
        );

        assertEquals(secondDriver.getId(), secondResult.getId());
        assertEquals(secondDriver.getFirstName(), secondResult.getFirstName());
        assertEquals(secondDriver.getLastName(), secondResult.getLastName());
        assertEquals(secondDriver.getPhoneNumber(), secondResult.getPhoneNumber());
        assertEquals(secondDriver.getSalary(), secondResult.getSalary());
        assertEquals(company.getId(), secondResult.getTransportCompanyId());
        assertEquals(company.getName(), secondResult.getTransportCompanyName());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryC.getId(), categoryC.getName())),
                secondResult.getQualifications()
        );
    }

    @Test
    public void givenNoDrivers_whenGetAllDrivers_thenReturnEmptyList() {
        List<DriverResponseDto> drivers = driverService.getAllDrivers();

        assertTrue(drivers.isEmpty());
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenGetAllDrivers_thenDriverIsReturnedOnlyOnce() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(), hazmat.getId()));

        List<DriverResponseDto> drivers = driverService.getAllDrivers();

        assertEquals(1, drivers.size());

        DriverResponseDto result = drivers.get(0);

        assertEquals(driver.getId(), result.getId());
        assertEquals(3, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    @Test
    public void givenTwoCompaniesWithDifferentDrivers_whenGetDriversByTransportCompanyId_thenReturnOnlyCompanyDrivers() {
        TransportCompany firstCompany = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        TransportCompany secondCompany = testDataFactory.persistTransportCompany(
                "Plovdiv Transport", "+359888333444", "plovdiv@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver firstDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                firstCompany.getId(), Set.of(categoryB.getId()));

        testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"),
                secondCompany.getId(), Set.of(categoryB.getId()));

        List<DriverResponseDto> drivers =
                driverService.getDriversByTransportCompanyId(firstCompany.getId());

        assertEquals(1, drivers.size());

        DriverResponseDto result = drivers.get(0);

        assertEquals(firstDriver.getId(), result.getId());
        assertEquals(firstDriver.getFirstName(), result.getFirstName());
        assertEquals(firstDriver.getLastName(), result.getLastName());
        assertEquals(firstDriver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(firstDriver.getSalary(), result.getSalary());
        assertEquals(firstCompany.getId(), result.getTransportCompanyId());
        assertEquals(firstCompany.getName(), result.getTransportCompanyName());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenCompanyWithoutDrivers_whenGetDriversByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        List<DriverResponseDto> drivers =
                driverService.getDriversByTransportCompanyId(company.getId());

        assertTrue(drivers.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenGetDriversByTransportCompanyId_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.getDriversByTransportCompanyId(nonExistingCompanyId)
        );

        assertEquals(
                "Transport company with id " + nonExistingCompanyId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenGetDriversByTransportCompanyId_thenDriverIsReturnedOnlyOnce() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(), hazmat.getId()));

        List<DriverResponseDto> drivers =
                driverService.getDriversByTransportCompanyId(company.getId());

        assertEquals(1, drivers.size());

        DriverResponseDto result = drivers.get(0);

        assertEquals(driver.getId(), result.getId());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(3, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    @Test
    public void givenExistingDriverAndValidDto_whenUpdateDriver_thenDriverIsUpdated() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(dto.getFirstName(), result.getFirstName());
        assertEquals(dto.getLastName(), result.getLastName());
        assertEquals(dto.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(dto.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenNonExistingDriverId_whenUpdateDriver_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.updateDriver(nonExistingDriverId, dto)
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );

        assertTrue(driverService.getAllDrivers().isEmpty());
    }

    @Test
    public void givenInvalidFirstName_whenUpdateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.updateDriver(driver.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("firstName")));

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenInvalidSalary_whenUpdateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("499.99"))
                .qualificationIds(Set.of(categoryB.getId()))
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.updateDriver(driver.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("salary")));

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenEmptyQualificationIds_whenUpdateDriver_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of())
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> driverService.updateDriver(driver.getId(), dto)
        );

        assertTrue(exception.getConstraintViolations().stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals("qualificationIds")));

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenNoDrivingCategory_whenUpdateDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(hazmat.getId(), flammable.getId()))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.updateDriver(driver.getId(), dto)
        );

        assertEquals(
                "Driver must have at least one driving category!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenExistingAndMissingQualificationIds_whenUpdateDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        long nonExistingQualificationId = 999L;

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryB.getId(), nonExistingQualificationId))
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.updateDriver(driver.getId(), dto)
        );

        assertEquals(
                "Unknown qualification IDs: [" + nonExistingQualificationId + "]",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenDuplicatePhoneNumber_whenUpdateDriver_thenOriginalDataAndQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        Driver firstDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        Driver secondDriver = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"),
                company.getId(), Set.of(categoryC.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName("Georgi")
                .lastName("Georgiev")
                .phoneNumber(secondDriver.getPhoneNumber())
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryC.getId()))
                .build();

        assertThrows(
                IllegalArgumentException.class,
                () -> driverService.updateDriver(firstDriver.getId(), dto)
        );

        DriverResponseDto result = driverService.getDriverById(firstDriver.getId());

        assertEquals(firstDriver.getId(), result.getId());
        assertEquals(firstDriver.getFirstName(), result.getFirstName());
        assertEquals(firstDriver.getLastName(), result.getLastName());
        assertEquals(firstDriver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(firstDriver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());
        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenOnlySalaryChanged_whenUpdateDriver_thenOtherDriverDataIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId(), hazmat.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .phoneNumber(driver.getPhoneNumber())
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryB.getId(), hazmat.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(dto.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    @Test
    public void givenAdditionalQualifications_whenUpdateDriver_thenExistingAndNewQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .phoneNumber(driver.getPhoneNumber())
                .salary(driver.getSalary())
                .qualificationIds(Set.of(
                        categoryB.getId(), categoryC.getId(), hazmat.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(3, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict qualification removal during driver updates.
    @Test
    public void givenFewerQualifications_whenUpdateDriver_thenOnlyRequestedQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(),
                        hazmat.getId(), flammable.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .phoneNumber(driver.getPhoneNumber())
                .salary(driver.getSalary())
                .qualificationIds(Set.of(categoryB.getId(), categoryC.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(2, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict the complete replacement of driver qualifications.
    @Test
    public void givenCompletelyDifferentQualifications_whenUpdateDriver_thenAllQualificationsAreReplaced() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification heavyCargo = testDataFactory.persistQualification("HEAVY_CARGO");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId(), hazmat.getId()));

        DriverDto dto = DriverDto.builder()
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .phoneNumber(driver.getPhoneNumber())
                .salary(driver.getSalary())
                .qualificationIds(Set.of(categoryC.getId(), heavyCargo.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(2, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(heavyCargo.getId(), heavyCargo.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict driver updates or qualification removal.
    @Test
    public void givenDriverWithExistingTrip_whenUpdateDriver_thenTripAssociationIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "TRUCK", categoryC.getId());

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CB1234AB", company.getId(), vehicleType.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryC.getId()));

        Trip trip = testDataFactory.persistTrip(
                company.getId(), driver.getId(), vehicle.getId());

        DriverDto dto = DriverDto.builder()
                .firstName("Petar")
                .lastName("Petrov")
                .phoneNumber("+359888654321")
                .salary(new BigDecimal("3200.00"))
                .qualificationIds(Set.of(categoryC.getId()))
                .build();

        DriverResponseDto result = driverService.updateDriver(driver.getId(), dto);

        assertEquals(driver.getId(), result.getId());
        assertEquals(dto.getFirstName(), result.getFirstName());
        assertEquals(dto.getLastName(), result.getLastName());
        assertEquals(dto.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(dto.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());

        try (Session session = sessionFactory.openSession()) {
            Trip existingTrip = session.find(Trip.class, trip.getId());

            assertNotNull(existingTrip);
            assertEquals(driver.getId(), existingTrip.getDriver().getId());
            assertEquals(vehicle.getId(), existingTrip.getVehicle().getId());
        }
    }

    @Test
    public void givenNewQualification_whenAddQualificationToDriver_thenExistingQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId(), categoryC.getId()));

        driverService.addQualificationToDriver(driver.getId(), hazmat.getId());

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(3, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    @Test
    public void givenNonExistingDriverId_whenAddQualificationToDriver_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.addQualificationToDriver(
                        nonExistingDriverId, categoryB.getId())
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenNonExistingQualificationId_whenAddQualificationToDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        long nonExistingQualificationId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.addQualificationToDriver(
                        driver.getId(), nonExistingQualificationId)
        );

        assertEquals(
                "Qualification with id " + nonExistingQualificationId + " does not exist!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    @Test
    public void givenAlreadyAssignedQualification_whenAddQualificationToDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.addQualificationToDriver(
                        driver.getId(), categoryB.getId())
        );

        assertEquals(
                "Driver with id " + driver.getId() +
                        " already has qualification with id " + categoryB.getId() + "!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    // TODO: Confirm with the lecturer whether existing trips
// restrict qualification removal.
    @Test
    public void givenTwoDrivingCategories_whenRemoveQualificationFromDriver_thenOtherQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryB.getId(), categoryC.getId(), hazmat.getId()));

        driverService.removeQualificationFromDriver(driver.getId(), categoryC.getId());

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(2, result.getQualifications().size());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(Qualification.class, categoryC.getId()));
        }
    }

    // TODO: Review this test after confirming the qualification
// removal rules with the lecturer.
    @Test
    public void givenNonExistingDriverId_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.removeQualificationFromDriver(
                        nonExistingDriverId, categoryB.getId())
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );
    }

    // TODO: Review this test after confirming the qualification
// removal rules with the lecturer.
    @Test
    public void givenNonExistingQualificationId_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        long nonExistingQualificationId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.removeQualificationFromDriver(
                        driver.getId(), nonExistingQualificationId)
        );

        assertEquals(
                "Qualification with id " + nonExistingQualificationId + " does not exist!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    // TODO: Review this test after confirming the qualification
// removal rules with the lecturer.
    @Test
    public void givenUnassignedQualification_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.removeQualificationFromDriver(
                        driver.getId(), hazmat.getId())
        );

        assertEquals(
                "Driver with id " + driver.getId() +
                        " does not have qualification with id " + hazmat.getId() + "!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    // TODO: Confirm with the lecturer whether a driver
// must always retain at least one driving category.
    @Test
    public void givenOnlyOneQualification_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.removeQualificationFromDriver(
                        driver.getId(), categoryB.getId())
        );

        assertEquals(
                "Driver must have at least one driving category!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(
                Set.of(new QualificationResponseDto(categoryB.getId(), categoryB.getName())),
                result.getQualifications()
        );
    }

    // TODO: Confirm with the lecturer whether the last driving
// category can be removed when additional qualifications exist.
    @Test
    public void givenLastDrivingCategoryAndAdditionalQualifications_whenRemoveQualificationFromDriver_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");
        Qualification flammable = testDataFactory.persistQualification("FLAMMABLE");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(),
                Set.of(categoryC.getId(), hazmat.getId(), flammable.getId()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.removeQualificationFromDriver(
                        driver.getId(), categoryC.getId())
        );

        assertEquals(
                "Driver must have at least one driving category!",
                exception.getMessage()
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName()),
                new QualificationResponseDto(flammable.getId(), flammable.getName())
        );

        assertEquals(expected, result.getQualifications());
    }

    // TODO: Confirm with the lecturer whether drivers
// without existing trips should be physically deleted.
    @Test
    public void givenDriverWithoutTrips_whenDeleteDriver_thenDriverIsDeleted() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryB.getId(), hazmat.getId()));

        driverService.deleteDriver(driver.getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.getDriverById(driver.getId())
        );

        assertEquals(
                "Driver with id " + driver.getId() + " does not exist!",
                exception.getMessage()
        );

        assertTrue(driverService.getAllDrivers().isEmpty());

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(TransportCompany.class, company.getId()));
            assertNotNull(session.find(Qualification.class, categoryB.getId()));
            assertNotNull(session.find(Qualification.class, hazmat.getId()));

            assertEquals(0L, session.createNativeQuery(
                            "SELECT COUNT(*) FROM driver_has_qualification " +
                                    "WHERE driver_person_id = :id",
                            Long.class)
                    .setParameter("id", driver.getId())
                    .getSingleResult());
        }
    }

    // TODO: Review this test after confirming the driver
// deletion strategy with the lecturer.
    @Test
    public void givenNonExistingDriverId_whenDeleteDriver_thenIllegalArgumentException() {
        long nonExistingDriverId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> driverService.deleteDriver(nonExistingDriverId)
        );

        assertEquals(
                "Driver with id " + nonExistingDriverId + " does not exist!",
                exception.getMessage()
        );
    }

    // TODO: Confirm with the lecturer how to handle
// the deletion of drivers with existing trips.
    @Test
    public void givenDriverWithExistingTrip_whenDeleteDriver_thenTransactionIsRolledBack() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryC = testDataFactory.persistQualification("CATEGORY_C");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "TRUCK", categoryC.getId());

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CB1234AB", company.getId(), vehicleType.getId());

        Driver driver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), Set.of(categoryC.getId(), hazmat.getId()));

        Trip trip = testDataFactory.persistTrip(
                company.getId(), driver.getId(), vehicle.getId());

        assertThrows(
                PersistenceException.class,
                () -> driverService.deleteDriver(driver.getId())
        );

        DriverResponseDto result = driverService.getDriverById(driver.getId());

        assertEquals(driver.getId(), result.getId());
        assertEquals(driver.getFirstName(), result.getFirstName());
        assertEquals(driver.getLastName(), result.getLastName());
        assertEquals(driver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(driver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryC.getId(), categoryC.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());

        try (Session session = sessionFactory.openSession()) {
            Trip existingTrip = session.find(Trip.class, trip.getId());

            assertNotNull(existingTrip);
            assertEquals(driver.getId(), existingTrip.getDriver().getId());
            assertEquals(vehicle.getId(), existingTrip.getVehicle().getId());
        }
    }

    // TODO: Review this test after confirming the driver
// deletion strategy with the lecturer.
    @Test
    public void givenTwoDriversWithSharedQualifications_whenDeleteDriver_thenOtherDriverAndQualificationsArePreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");
        Qualification hazmat = testDataFactory.persistQualification("HAZMAT");

        Set<Long> qualificationIds = Set.of(categoryB.getId(), hazmat.getId());

        Driver firstDriver = testDataFactory.persistDriver(
                "Ivan", "Ivanov", "+359888123456",
                new BigDecimal("2500.50"),
                company.getId(), qualificationIds);

        Driver secondDriver = testDataFactory.persistDriver(
                "Petar", "Petrov", "+359888654321",
                new BigDecimal("2800.00"),
                company.getId(), qualificationIds);

        driverService.deleteDriver(firstDriver.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> driverService.getDriverById(firstDriver.getId())
        );

        List<DriverResponseDto> drivers = driverService.getAllDrivers();

        assertEquals(1, drivers.size());

        DriverResponseDto result = drivers.get(0);

        assertEquals(secondDriver.getId(), result.getId());
        assertEquals(secondDriver.getFirstName(), result.getFirstName());
        assertEquals(secondDriver.getLastName(), result.getLastName());
        assertEquals(secondDriver.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(secondDriver.getSalary(), result.getSalary());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(company.getName(), result.getTransportCompanyName());

        Set<QualificationResponseDto> expected = Set.of(
                new QualificationResponseDto(categoryB.getId(), categoryB.getName()),
                new QualificationResponseDto(hazmat.getId(), hazmat.getName())
        );

        assertEquals(expected, result.getQualifications());

        try (Session session = sessionFactory.openSession()) {
            assertNotNull(session.find(TransportCompany.class, company.getId()));
            assertNotNull(session.find(Qualification.class, categoryB.getId()));
            assertNotNull(session.find(Qualification.class, hazmat.getId()));
        }
    }
}