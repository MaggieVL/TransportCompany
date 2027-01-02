package org.example.service.impl;

import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import org.example.configuration.BaseIntegrationTest;
import org.example.dto.VehicleDto;
import org.example.dto.VehicleResponseDto;
import org.example.entity.*;
import org.example.service.VehicleService;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class VehicleServiceImplTest extends BaseIntegrationTest {

    private final VehicleService vehicleService = new VehicleServiceImpl();

    @Test
    public void givenValidVehicleDto_whenCreateVehicle_thenVehicleIsCreated() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.createVehicle(transportCompany.getId(), dto);

        assertNotNull(responseDto);
        assertTrue(responseDto.getId() > 0);
        assertEquals("CA1234AB", responseDto.getVehicleNumber());
        assertEquals(dto.getLoadCapacity(), responseDto.getLoadCapacity());
        assertEquals(dto.getPassengerCapacity(), responseDto.getPassengerCapacity());
        assertEquals(vehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("TRUCK", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(qualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", responseDto.getRequiredQualificationName());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, responseDto.getId());

            assertNotNull(vehicleFound);
            assertEquals(responseDto.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(dto.getLoadCapacity(), vehicleFound.getLoadCapacity());
            assertEquals(dto.getPassengerCapacity(), vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "CA-1234AB, true, vehicleNumber",
            "CA1234AB, false, vehicleTypeId"
    })
    public void givenInvalidVehicleDto_whenCreateVehicle_thenConstraintViolationException(
            String vehicleNumber, boolean validVehicleTypeId, String expectedField) {

        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicleNumber)
                .vehicleTypeId(validVehicleTypeId ? vehicleType.getId() : 0L)
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.createVehicle(transportCompany.getId(), dto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());

        assertEquals(expectedField,
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getPropertyPath()
                        .toString());

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenCreateVehicle_thenIllegalArgumentException() {
        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        long nonExistingCompanyId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.createVehicle(nonExistingCompanyId, dto);
                    }
                }
        );

        assertEquals(
                "Transport company with id " + nonExistingCompanyId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenNonExistingVehicleTypeId_whenCreateVehicle_thenIllegalArgumentException() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        long nonExistingVehicleTypeId = 999L;

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(nonExistingVehicleTypeId)
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.createVehicle(transportCompany.getId(), dto);
                    }
                }
        );

        assertEquals(
                "Vehicle type with id " + nonExistingVehicleTypeId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @Test
    public void givenDuplicateVehicleNumber_whenCreateVehicle_thenIllegalArgumentException() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle existingVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.createVehicle(transportCompany.getId(), dto);
                    }
                }
        );

        assertEquals(
                "Vehicle with this registration number already exists!",
                exception.getMessage()
        );

        assertInstanceOf(PersistenceException.class, exception.getCause());

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(1L, vehicleCount);

            Vehicle vehicleFound =
                    session.find(Vehicle.class, existingVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
        }
    }

    @Test
    public void givenLoadCapacityAboveMaximum_whenCreateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("500.01"))
                .passengerCapacity(4)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.createVehicle(company.getId(), dto)
        );

        assertEquals(
                "Load capacity cannot exceed 500.00 kg for vehicle type CAR!",
                exception.getMessage()
        );

        assertTrue(vehicleService.getAllVehicles().isEmpty());
    }

    @Test
    public void givenPassengerCapacityAboveMaximum_whenCreateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(9)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.createVehicle(company.getId(), dto)
        );

        assertEquals(
                "Passenger capacity cannot exceed 8 for vehicle type CAR!",
                exception.getMessage()
        );

        assertTrue(vehicleService.getAllVehicles().isEmpty());
    }

    @Test
    public void givenMaximumCapacities_whenCreateVehicle_thenVehicleIsCreated() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(8)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.createVehicle(company.getId(), dto);

        assertEquals(dto.getLoadCapacity(), responseDto.getLoadCapacity());
        assertEquals(dto.getPassengerCapacity(), responseDto.getPassengerCapacity());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound = session.find(Vehicle.class, responseDto.getId());

            assertNotNull(vehicleFound);
            assertEquals(dto.getLoadCapacity(), vehicleFound.getLoadCapacity());
            assertEquals(dto.getPassengerCapacity(), vehicleFound.getPassengerCapacity());
        }
    }

    @Test
    public void givenBothCapacitiesZero_whenCreateVehicle_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("0.00"))
                .passengerCapacity(0)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> vehicleService.createVehicle(company.getId(), dto)
        );

        assertEquals(1, exception.getConstraintViolations().size());

        assertEquals(
                "Load capacity and passenger capacity cannot both be zero!",
                exception.getConstraintViolations().iterator().next().getMessage()
        );

        assertTrue(vehicleService.getAllVehicles().isEmpty());
    }



    @Test
    public void givenExistingVehicleId_whenGetVehicleById_thenReturnVehicleResponseDto() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleResponseDto responseDto =
                vehicleService.getVehicleById(vehicle.getId());

        assertNotNull(responseDto);
        assertEquals(vehicle.getId(), responseDto.getId());
        assertEquals("CA1234AB", responseDto.getVehicleNumber());
        assertEquals(new BigDecimal("400.00"), responseDto.getLoadCapacity());
        assertEquals(1, responseDto.getPassengerCapacity());
        assertEquals(vehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("TRUCK", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(qualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", responseDto.getRequiredQualificationName());
    }

    @Test
    public void givenNonExistingVehicleId_whenGetVehicleById_thenIllegalArgumentException() {
        long nonExistingVehicleId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.getVehicleById(nonExistingVehicleId);
                    }
                }
        );

        assertEquals(
                "Vehicle with id " + nonExistingVehicleId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenTwoVehicles_whenGetAllVehicles_thenReturnAllVehicleResponseDtos() {
        TransportCompany firstCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        TransportCompany secondCompany =
                testDataFactory.persistTransportCompany(
                        "Express Transport",
                        "+359888654321",
                        "express@example.com"
                );

        Qualification firstQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification secondQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType firstVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", firstQualification.getId());

        VehicleType secondVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", secondQualification.getId());

        Vehicle firstVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        firstCompany.getId(),
                        firstVehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        secondCompany.getId(),
                        secondVehicleType.getId()
                );

        List<VehicleResponseDto> vehicles = vehicleService.getAllVehicles();

        assertEquals(2, vehicles.size());

        vehicles.sort(Comparator.comparing(VehicleResponseDto::getVehicleNumber));

        VehicleResponseDto firstVehicleDto = vehicles.get(0);
        VehicleResponseDto secondVehicleDto = vehicles.get(1);

        assertEquals(firstVehicle.getId(), firstVehicleDto.getId());
        assertEquals("CA1234AB", firstVehicleDto.getVehicleNumber());
        assertEquals(firstVehicle.getLoadCapacity(), firstVehicleDto.getLoadCapacity());
        assertEquals(firstVehicle.getPassengerCapacity(), firstVehicleDto.getPassengerCapacity());
        assertEquals(firstVehicleType.getId(), firstVehicleDto.getVehicleTypeId());
        assertEquals("TRUCK", firstVehicleDto.getVehicleTypeName());
        assertEquals(firstCompany.getId(), firstVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", firstVehicleDto.getTransportCompanyName());
        assertEquals(firstQualification.getId(), firstVehicleDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", firstVehicleDto.getRequiredQualificationName());

        assertEquals(secondVehicle.getId(), secondVehicleDto.getId());
        assertEquals("CB5678CD", secondVehicleDto.getVehicleNumber());
        assertEquals(secondVehicle.getLoadCapacity(), secondVehicleDto.getLoadCapacity());
        assertEquals(secondVehicle.getPassengerCapacity(), secondVehicleDto.getPassengerCapacity());
        assertEquals(secondVehicleType.getId(), secondVehicleDto.getVehicleTypeId());
        assertEquals("BUS", secondVehicleDto.getVehicleTypeName());
        assertEquals(secondCompany.getId(), secondVehicleDto.getTransportCompanyId());
        assertEquals("Express Transport", secondVehicleDto.getTransportCompanyName());
        assertEquals(secondQualification.getId(), secondVehicleDto.getRequiredQualificationId());
        assertEquals("CATEGORY_D", secondVehicleDto.getRequiredQualificationName());
    }

    @Test
    public void givenNoVehicles_whenGetAllVehicles_thenReturnEmptyList() {
        List<VehicleResponseDto> vehicles = vehicleService.getAllVehicles();

        assertNotNull(vehicles);
        assertTrue(vehicles.isEmpty());
    }

    @Test
    public void givenTwoCompaniesWithDifferentVehicles_whenGetVehiclesByTransportCompanyId_thenReturnOnlyCompanyVehicles() {
        TransportCompany firstCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        TransportCompany secondCompany =
                testDataFactory.persistTransportCompany(
                        "Express Transport",
                        "+359888654321",
                        "express@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle firstVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        firstCompany.getId(),
                        vehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        firstCompany.getId(),
                        vehicleType.getId()
                );

        testDataFactory.persistVehicle(
                "CA9876AB",
                secondCompany.getId(),
                vehicleType.getId()
        );

        List<VehicleResponseDto> vehicles =
                vehicleService.getVehiclesByTransportCompanyId(firstCompany.getId());

        assertEquals(2, vehicles.size());

        vehicles.sort(Comparator.comparing(VehicleResponseDto::getVehicleNumber));

        VehicleResponseDto firstVehicleDto = vehicles.get(0);
        VehicleResponseDto secondVehicleDto = vehicles.get(1);

        assertEquals(firstVehicle.getId(), firstVehicleDto.getId());
        assertEquals("CA1234AB", firstVehicleDto.getVehicleNumber());
        assertEquals(firstVehicle.getLoadCapacity(), firstVehicleDto.getLoadCapacity());
        assertEquals(firstVehicle.getPassengerCapacity(), firstVehicleDto.getPassengerCapacity());
        assertEquals(firstCompany.getId(), firstVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", firstVehicleDto.getTransportCompanyName());

        assertEquals(secondVehicle.getId(), secondVehicleDto.getId());
        assertEquals("CB5678CD", secondVehicleDto.getVehicleNumber());
        assertEquals(secondVehicle.getLoadCapacity(), secondVehicleDto.getLoadCapacity());
        assertEquals(secondVehicle.getPassengerCapacity(), secondVehicleDto.getPassengerCapacity());
        assertEquals(firstCompany.getId(), secondVehicleDto.getTransportCompanyId());
        assertEquals("Speed Transport", secondVehicleDto.getTransportCompanyName());
    }

    @Test
    public void givenCompanyWithoutVehicles_whenGetVehiclesByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        List<VehicleResponseDto> vehicles =
                vehicleService.getVehiclesByTransportCompanyId(transportCompany.getId());

        assertNotNull(vehicles);
        assertTrue(vehicles.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenGetVehiclesByTransportCompanyId_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.getVehiclesByTransportCompanyId(nonExistingCompanyId);
                    }
                }
        );

        assertEquals(
                "Transport company with id " + nonExistingCompanyId + " does not exist!",
                exception.getMessage()
        );
    }

    @Test
    public void givenExistingVehicleAndValidDto_whenUpdateVehicle_thenVehicleIsUpdatedAndCompanyIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(updatedVehicleType.getId())
                .loadCapacity(new BigDecimal("450.00"))
                .passengerCapacity(2)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.updateVehicle(originalVehicle.getId(), dto);

        assertNotNull(responseDto);
        assertEquals(originalVehicle.getId(), responseDto.getId());
        assertEquals("CB5678CD", responseDto.getVehicleNumber());
        assertEquals(dto.getLoadCapacity(), responseDto.getLoadCapacity());
        assertEquals(dto.getPassengerCapacity(), responseDto.getPassengerCapacity());
        assertEquals(updatedVehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("BUS", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(updatedQualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_D", responseDto.getRequiredQualificationName());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());
            assertEquals(dto.getLoadCapacity(), vehicleFound.getLoadCapacity());
            assertEquals(dto.getPassengerCapacity(), vehicleFound.getPassengerCapacity());
            assertEquals(updatedVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals(updatedQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
        }
    }

    @Test
    public void givenNonExistingVehicleId_whenUpdateVehicle_thenIllegalArgumentException() {
        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        long nonExistingVehicleId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.updateVehicle(nonExistingVehicleId, dto);
                    }
                }
        );

        assertEquals(
                "Vehicle with id " + nonExistingVehicleId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Long vehicleCount = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v", Long.class)
                    .getSingleResult();

            assertEquals(0L, vehicleCount);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "CA-1234AB, true, vehicleNumber",
            "CB5678CD, false, vehicleTypeId"
    })
    public void givenInvalidVehicleDto_whenUpdateVehicle_thenConstraintViolationException(
            String vehicleNumber, boolean validVehicleTypeId, String expectedField) {

        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicleNumber)
                .vehicleTypeId(validVehicleTypeId ? vehicleType.getId() : 0L)
                .loadCapacity(new BigDecimal("450.00"))
                .passengerCapacity(2)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.updateVehicle(originalVehicle.getId(), dto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());

        assertEquals(expectedField,
                exception.getConstraintViolations()
                        .iterator()
                        .next()
                        .getPropertyPath()
                        .toString());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());

            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(qualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());
        }
    }

    @Test
    public void givenNonExistingVehicleTypeId_whenUpdateVehicle_thenOriginalVehicleIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        long nonExistingVehicleTypeId = 999L;

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(nonExistingVehicleTypeId)
                .loadCapacity(new BigDecimal("450.00"))
                .passengerCapacity(2)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.updateVehicle(originalVehicle.getId(), dto);
                    }
                }
        );

        assertEquals(
                "Vehicle type with id " + nonExistingVehicleTypeId + " does not exist!",
                exception.getMessage()
        );

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());

            assertEquals(originalVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(qualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());
        }
    }

    @Test
    public void givenDuplicateVehicleNumber_whenUpdateVehicle_thenTransactionIsRolledBack() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        Vehicle secondVehicle =
                testDataFactory.persistVehicle(
                        "CB5678CD",
                        transportCompany.getId(),
                        updatedVehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(secondVehicle.getVehicleNumber())
                .vehicleTypeId(updatedVehicleType.getId())
                .loadCapacity(new BigDecimal("450.00"))
                .passengerCapacity(2)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.updateVehicle(originalVehicle.getId(), dto);
                    }
                }
        );

        assertEquals(
                "Vehicle with this registration number already exists!",
                exception.getMessage()
        );

        assertInstanceOf(PersistenceException.class, exception.getCause());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());

            assertEquals(originalVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals("TRUCK",
                    vehicleFound.getVehicleType().getName());

            assertEquals(originalQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals("CATEGORY_C",
                    vehicleFound.getVehicleType().getQualification().getName());

            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
            assertEquals("Speed Transport",
                    vehicleFound.getTransportCompany().getName());
        }
    }

    @Test
    public void givenUnchangedVehicleNumber_whenUpdateVehicle_thenVehicleTypeIsUpdated() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification originalQualification =
                testDataFactory.persistQualification("CATEGORY_C");

        Qualification updatedQualification =
                testDataFactory.persistQualification("CATEGORY_D");

        VehicleType originalVehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", originalQualification.getId());

        VehicleType updatedVehicleType =
                testDataFactory.persistVehicleType(
                        "BUS", updatedQualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        originalVehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(originalVehicle.getVehicleNumber())
                .vehicleTypeId(updatedVehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.updateVehicle(originalVehicle.getId(), dto);

        assertNotNull(responseDto);
        assertEquals(originalVehicle.getId(), responseDto.getId());
        assertEquals("CA1234AB", responseDto.getVehicleNumber());
        assertEquals(new BigDecimal("400.00"), responseDto.getLoadCapacity());
        assertEquals(1, responseDto.getPassengerCapacity());
        assertEquals(updatedVehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("BUS", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(updatedQualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_D", responseDto.getRequiredQualificationName());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(updatedVehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(updatedQualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
        }
    }

    @Test
    public void givenUnchangedVehicleType_whenUpdateVehicle_thenVehicleNumberIsUpdated() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.updateVehicle(originalVehicle.getId(), dto);

        assertNotNull(responseDto);
        assertEquals(originalVehicle.getId(), responseDto.getId());
        assertEquals("CB5678CD", responseDto.getVehicleNumber());
        assertEquals(new BigDecimal("400.00"), responseDto.getLoadCapacity());
        assertEquals(1, responseDto.getPassengerCapacity());
        assertEquals(vehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("TRUCK", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(qualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", responseDto.getRequiredQualificationName());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(qualification.getId(),
                    vehicleFound.getVehicleType().getQualification().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());
        }
    }

    // Verifies that updating the vehicle number preserves existing trip associations.
// TODO: Clarify with the lecturer whether vehicle type changes should be allowed
// for vehicles with existing trips and update this test accordingly.
    @Test
    public void givenVehicleWithExistingTrip_whenUpdateVehicle_thenTripAssociationIsPreserved() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle originalVehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Driver driver =
                testDataFactory.persistDriver(
                        "Ivan",
                        "Ivanov",
                        "+359887123456",
                        new BigDecimal("2500.00"),
                        transportCompany.getId(),
                        Set.of(qualification.getId())
                );

        Trip trip =
                testDataFactory.persistTrip(
                        transportCompany.getId(),
                        driver.getId(),
                        originalVehicle.getId()
                );

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("400.00"))
                .passengerCapacity(1)
                .build();

        VehicleResponseDto responseDto =
                vehicleService.updateVehicle(originalVehicle.getId(), dto);

        assertNotNull(responseDto);
        assertEquals(originalVehicle.getId(), responseDto.getId());
        assertEquals("CB5678CD", responseDto.getVehicleNumber());
        assertEquals(new BigDecimal("400.00"), responseDto.getLoadCapacity());
        assertEquals(1, responseDto.getPassengerCapacity());
        assertEquals(vehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals("TRUCK", responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals("Speed Transport", responseDto.getTransportCompanyName());
        assertEquals(qualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals("CATEGORY_C", responseDto.getRequiredQualificationName());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, originalVehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(originalVehicle.getId(), vehicleFound.getId());
            assertEquals("CB5678CD", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());

            Trip tripFound = session.find(Trip.class, trip.getId());

            assertNotNull(tripFound);
            assertEquals(trip.getId(), tripFound.getId());
            assertEquals(originalVehicle.getId(), tripFound.getVehicle().getId());
            assertEquals("CB5678CD", tripFound.getVehicle().getVehicleNumber());
            assertEquals(driver.getId(), tripFound.getDriver().getId());
            assertEquals(transportCompany.getId(),
                    tripFound.getTransportCompany().getId());
        }
    }

    @Test
    public void givenLoadCapacityAboveMaximum_whenUpdateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("500.01"))
                .passengerCapacity(6)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.updateVehicle(vehicle.getId(), dto)
        );

        assertEquals(
                "Load capacity cannot exceed 500.00 kg for vehicle type CAR!",
                exception.getMessage()
        );

        VehicleResponseDto result = vehicleService.getVehicleById(vehicle.getId());

        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(vehicleType.getId(), result.getVehicleTypeId());
        assertEquals(vehicle.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), result.getPassengerCapacity());
        assertEquals(company.getId(), result.getTransportCompanyId());
    }

    @Test
    public void givenPassengerCapacityAboveMaximum_whenUpdateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("450.00"))
                .passengerCapacity(9)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.updateVehicle(vehicle.getId(), dto)
        );

        assertEquals(
                "Passenger capacity cannot exceed 8 for vehicle type CAR!",
                exception.getMessage()
        );

        VehicleResponseDto result = vehicleService.getVehicleById(vehicle.getId());

        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(vehicleType.getId(), result.getVehicleTypeId());
        assertEquals(vehicle.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), result.getPassengerCapacity());
        assertEquals(company.getId(), result.getTransportCompanyId());
    }

    @Test
    public void givenMaximumCapacities_whenUpdateVehicle_thenVehicleIsUpdated() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(8)
                .build();

        VehicleResponseDto result = vehicleService.updateVehicle(vehicle.getId(), dto);

        assertEquals(vehicle.getId(), result.getId());
        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(vehicleType.getId(), result.getVehicleTypeId());
        assertEquals(company.getId(), result.getTransportCompanyId());
        assertEquals(dto.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(dto.getPassengerCapacity(), result.getPassengerCapacity());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound = session.find(Vehicle.class, vehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(dto.getLoadCapacity(), vehicleFound.getLoadCapacity());
            assertEquals(dto.getPassengerCapacity(), vehicleFound.getPassengerCapacity());
        }
    }

    @Test
    public void givenBothCapacitiesZero_whenUpdateVehicle_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType vehicleType = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), vehicleType.getId(),
                new BigDecimal("400.00"), 4);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CB5678CD")
                .vehicleTypeId(vehicleType.getId())
                .loadCapacity(new BigDecimal("0.00"))
                .passengerCapacity(0)
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> vehicleService.updateVehicle(vehicle.getId(), dto)
        );

        assertEquals(1, exception.getConstraintViolations().size());

        assertEquals(
                "Load capacity and passenger capacity cannot both be zero!",
                exception.getConstraintViolations().iterator().next().getMessage()
        );

        VehicleResponseDto result = vehicleService.getVehicleById(vehicle.getId());

        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(vehicleType.getId(), result.getVehicleTypeId());
        assertEquals(vehicle.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), result.getPassengerCapacity());
        assertEquals(company.getId(), result.getTransportCompanyId());
    }

    // TODO: Confirm with the lecturer whether vehicle type and capacity
// changes should be allowed for vehicles with existing trips.
    @Test
    public void givenNewVehicleTypeWithLowerMaxLoadCapacity_whenUpdateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryB = testDataFactory.persistQualification("CATEGORY_B");

        VehicleType van = testDataFactory.persistVehicleType(
                "VAN", categoryB.getId(), new BigDecimal("1500.00"), 8);

        VehicleType car = testDataFactory.persistVehicleType(
                "CAR", categoryB.getId(), new BigDecimal("500.00"), 8);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), van.getId(),
                new BigDecimal("1200.00"), 4);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleTypeId(car.getId())
                .loadCapacity(vehicle.getLoadCapacity())
                .passengerCapacity(vehicle.getPassengerCapacity())
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.updateVehicle(vehicle.getId(), dto)
        );

        assertEquals(
                "Load capacity cannot exceed 500.00 kg for vehicle type CAR!",
                exception.getMessage()
        );

        VehicleResponseDto result = vehicleService.getVehicleById(vehicle.getId());

        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(van.getId(), result.getVehicleTypeId());
        assertEquals(van.getName(), result.getVehicleTypeName());
        assertEquals(vehicle.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), result.getPassengerCapacity());
        assertEquals(company.getId(), result.getTransportCompanyId());
    }

    // TODO: Confirm with the lecturer whether vehicle type and capacity
// changes should be allowed for vehicles with existing trips.
    @Test
    public void givenNewVehicleTypeWithLowerMaxPassengerCapacity_whenUpdateVehicle_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Sofia Transport", "+359888111222", "sofia@example.com");

        Qualification categoryD = testDataFactory.persistQualification("CATEGORY_D");
        Qualification categoryD1 = testDataFactory.persistQualification("CATEGORY_D1");

        VehicleType bus = testDataFactory.persistVehicleType(
                "BUS", categoryD.getId(), new BigDecimal("3000.00"), 80);

        VehicleType minibus = testDataFactory.persistVehicleType(
                "MINIBUS", categoryD1.getId(), new BigDecimal("1000.00"), 16);

        Vehicle vehicle = testDataFactory.persistVehicle(
                "CA1234AB", company.getId(), bus.getId(),
                new BigDecimal("800.00"), 50);

        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleTypeId(minibus.getId())
                .loadCapacity(vehicle.getLoadCapacity())
                .passengerCapacity(vehicle.getPassengerCapacity())
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.updateVehicle(vehicle.getId(), dto)
        );

        assertEquals(
                "Passenger capacity cannot exceed 16 for vehicle type MINIBUS!",
                exception.getMessage()
        );

        VehicleResponseDto result = vehicleService.getVehicleById(vehicle.getId());

        assertEquals(vehicle.getVehicleNumber(), result.getVehicleNumber());
        assertEquals(bus.getId(), result.getVehicleTypeId());
        assertEquals(bus.getName(), result.getVehicleTypeName());
        assertEquals(categoryD.getId(), result.getRequiredQualificationId());
        assertEquals(vehicle.getLoadCapacity(), result.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), result.getPassengerCapacity());
        assertEquals(company.getId(), result.getTransportCompanyId());
    }



    // Verifies the current physical deletion of a vehicle without associated trips.
// TODO: Review this test after clarifying the deletion strategy with the lecturer.
    @Test
    public void givenExistingVehicleWithoutTrips_whenDeleteVehicle_thenVehicleIsDeleted() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        vehicleService.deleteVehicle(vehicle.getId());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, vehicle.getId());

            assertNull(vehicleFound);

            assertNotNull(session.find(
                    TransportCompany.class, transportCompany.getId()));

            assertNotNull(session.find(
                    VehicleType.class, vehicleType.getId()));

            assertNotNull(session.find(
                    Qualification.class, qualification.getId()));
        }
    }

    // Verifies that deleting a non-existing vehicle throws an IllegalArgumentException.
// TODO: Review this test after clarifying the deletion strategy with the lecturer.
    @Test
    public void givenNonExistingVehicleId_whenDeleteVehicle_thenIllegalArgumentException() {
        long nonExistingVehicleId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.deleteVehicle(nonExistingVehicleId);
                    }
                }
        );

        assertEquals(
                "Vehicle with id " + nonExistingVehicleId + " does not exist!",
                exception.getMessage()
        );
    }

    // Verifies that deleting a vehicle with an existing trip violates
// the foreign key constraint and rolls back the transaction.
// TODO: Review this test after clarifying the deletion strategy
// for vehicles with existing trips with the lecturer.
    @Test
    public void givenVehicleWithExistingTrip_whenDeleteVehicle_thenTransactionIsRolledBack() {
        TransportCompany transportCompany =
                testDataFactory.persistTransportCompany(
                        "Speed Transport",
                        "+359888123456",
                        "speed@example.com"
                );

        Qualification qualification =
                testDataFactory.persistQualification("CATEGORY_C");

        VehicleType vehicleType =
                testDataFactory.persistVehicleType(
                        "TRUCK", qualification.getId());

        Vehicle vehicle =
                testDataFactory.persistVehicle(
                        "CA1234AB",
                        transportCompany.getId(),
                        vehicleType.getId()
                );

        Driver driver =
                testDataFactory.persistDriver(
                        "Ivan",
                        "Ivanov",
                        "+359887123456",
                        new BigDecimal("2500.00"),
                        transportCompany.getId(),
                        Set.of(qualification.getId())
                );

        Trip trip =
                testDataFactory.persistTrip(
                        transportCompany.getId(),
                        driver.getId(),
                        vehicle.getId()
                );

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        vehicleService.deleteVehicle(vehicle.getId());
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23503", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            Vehicle vehicleFound =
                    session.find(Vehicle.class, vehicle.getId());

            assertNotNull(vehicleFound);
            assertEquals(vehicle.getId(), vehicleFound.getId());
            assertEquals("CA1234AB", vehicleFound.getVehicleNumber());
            assertEquals(new BigDecimal("400.00"), vehicleFound.getLoadCapacity());
            assertEquals(1, vehicleFound.getPassengerCapacity());
            assertEquals(vehicleType.getId(),
                    vehicleFound.getVehicleType().getId());
            assertEquals(transportCompany.getId(),
                    vehicleFound.getTransportCompany().getId());

            Trip tripFound = session.find(Trip.class, trip.getId());

            assertNotNull(tripFound);
            assertEquals(trip.getId(), tripFound.getId());
            assertEquals(vehicle.getId(), tripFound.getVehicle().getId());
            assertEquals(driver.getId(), tripFound.getDriver().getId());
            assertEquals(transportCompany.getId(),
                    tripFound.getTransportCompany().getId());
        }
    }


}