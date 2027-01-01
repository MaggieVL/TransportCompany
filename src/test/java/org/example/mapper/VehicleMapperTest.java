package org.example.mapper;

import org.example.dto.VehicleDto;
import org.example.entity.Vehicle;
import org.example.entity.VehicleType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.example.dto.VehicleResponseDto;
import org.example.entity.Qualification;
import org.example.entity.TransportCompany;

class VehicleMapperTest {

    @Test
    public void givenVehicleDto_whenToEntity_thenVehicleNumberIsMapped() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .build();

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        assertNotNull(vehicle);
        assertEquals(dto.getVehicleNumber(), vehicle.getVehicleNumber());
    }

    @Test
    public void givenVehicleDto_whenToEntity_thenVehicleTypeAndTransportCompanyAreNull() {
        VehicleDto dto = VehicleDto.builder()
                .vehicleNumber("CA1234AB")
                .vehicleTypeId(4L)
                .build();

        Vehicle vehicle = VehicleMapper.toEntity(dto);

        assertNotNull(vehicle);
        assertNull(vehicle.getVehicleType());
        assertNull(vehicle.getTransportCompany());
    }

    @Test
    public void givenVehicle_whenToDto_thenVehicleDtoIsMappedCorrectly() {
        VehicleType vehicleType = new VehicleType();
        vehicleType.setId(4L);
        vehicleType.setName("TRUCK");

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setVehicleType(vehicleType);

        VehicleDto dto = VehicleMapper.toDto(vehicle);

        assertNotNull(dto);
        assertEquals(vehicle.getVehicleNumber(), dto.getVehicleNumber());
        assertEquals(vehicleType.getId(), dto.getVehicleTypeId());
    }

    @Test
    public void givenVehicle_whenToResponseDto_thenVehicleResponseDtoIsMappedCorrectly() {
        Qualification qualification = new Qualification();
        qualification.setId(3L);
        qualification.setName("CATEGORY_C");

        VehicleType vehicleType = new VehicleType();
        vehicleType.setId(4L);
        vehicleType.setName("TRUCK");
        vehicleType.setQualification(qualification);

        TransportCompany transportCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("Sofia")
                .phoneNumber("+359888123456")
                .email("speed@example.com")
                .build();

        transportCompany.setId(2L);

        Vehicle vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setVehicleNumber("CA1234AB");
        vehicle.setVehicleType(vehicleType);
        vehicle.setTransportCompany(transportCompany);

        VehicleResponseDto responseDto = VehicleMapper.toResponseDto(vehicle);

        assertNotNull(responseDto);
        assertEquals(vehicle.getId(), responseDto.getId());
        assertEquals(vehicle.getVehicleNumber(), responseDto.getVehicleNumber());
        assertEquals(vehicleType.getId(), responseDto.getVehicleTypeId());
        assertEquals(vehicleType.getName(), responseDto.getVehicleTypeName());
        assertEquals(transportCompany.getId(), responseDto.getTransportCompanyId());
        assertEquals(transportCompany.getName(), responseDto.getTransportCompanyName());
        assertEquals(qualification.getId(), responseDto.getRequiredQualificationId());
        assertEquals(qualification.getName(), responseDto.getRequiredQualificationName());
    }
}