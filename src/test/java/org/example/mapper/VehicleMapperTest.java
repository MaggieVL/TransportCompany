package org.example.mapper;

import org.example.dto.VehicleDto;
import org.example.dto.VehicleResponseDto;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VehicleMapperTest {

    @Test
    public void givenVehicleDto_whenToEntity_thenVehicleFieldsAreMapped() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        assertEquals(dto.getVehicleNumber(), vehicle.getVehicleNumber());
        assertEquals(dto.getLoadCapacity(), vehicle.getLoadCapacity());
        assertEquals(dto.getPassengerCapacity(), vehicle.getPassengerCapacity());
    }

    @Test
    public void givenVehicleDto_whenToEntity_thenAssociationsRemainNull() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .loadCapacity(new BigDecimal("500.00"))
                .passengerCapacity(4)
                .build();

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        assertNull(vehicle.getVehicleType());
        assertNull(vehicle.getTransportCompany());
    }

    @Test
    public void givenVehicle_whenToDto_thenAllFieldsAreMapped() {
        VehicleType vehicleType = new VehicleType();
        vehicleType.setId(4L);
        vehicleType.setName("CAR");

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setVehicleType(vehicleType);
        vehicle.setLoadCapacity(new BigDecimal("500.00"));
        vehicle.setPassengerCapacity(4);

        VehicleDto dto = VehicleMapper.toDto(vehicle);

        assertEquals(vehicle.getVehicleNumber(), dto.getVehicleNumber());
        assertEquals(vehicleType.getId(), dto.getVehicleTypeId());
        assertEquals(vehicle.getLoadCapacity(), dto.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), dto.getPassengerCapacity());
    }

    @Test
    public void givenVehicleWithAssociations_whenToResponseDto_thenAllFieldsAreMapped() {
        Qualification qualification = new Qualification();
        qualification.setId(1L);
        qualification.setName("CATEGORY_B");

        VehicleType vehicleType = new VehicleType();
        vehicleType.setId(2L);
        vehicleType.setName("CAR");
        vehicleType.setQualification(qualification);
        vehicleType.setMaxLoadCapacity(new BigDecimal("500.00"));
        vehicleType.setMaxPassengerCapacity(8);

        TransportCompany company = new TransportCompany();
        company.setId(3L);
        company.setName("Sofia Transport");

        Vehicle vehicle = new Vehicle();
        vehicle.setId(4L);
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setVehicleType(vehicleType);
        vehicle.setTransportCompany(company);
        vehicle.setLoadCapacity(new BigDecimal("400.00"));
        vehicle.setPassengerCapacity(4);

        VehicleResponseDto dto = VehicleMapper.toResponseDto(vehicle);

        assertEquals(vehicle.getId(), dto.getId());
        assertEquals(vehicle.getVehicleNumber(), dto.getVehicleNumber());
        assertEquals(vehicleType.getId(), dto.getVehicleTypeId());
        assertEquals(vehicleType.getName(), dto.getVehicleTypeName());
        assertEquals(company.getId(), dto.getTransportCompanyId());
        assertEquals(company.getName(), dto.getTransportCompanyName());
        assertEquals(qualification.getId(), dto.getRequiredQualificationId());
        assertEquals(qualification.getName(), dto.getRequiredQualificationName());
        assertEquals(vehicle.getLoadCapacity(), dto.getLoadCapacity());
        assertEquals(vehicle.getPassengerCapacity(), dto.getPassengerCapacity());
    }
}