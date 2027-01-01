package org.example.mapper;

import org.example.dto.DriverDto;
import org.example.entity.Driver;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.example.entity.Qualification;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.example.dto.DriverResponseDto;
import org.example.dto.QualificationResponseDto;
import org.example.entity.TransportCompany;

class DriverMapperTest {

    @Test
    public void givenValidDriverDto_whenToEntity_thenMapPersonalDataAndSalary() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(7L, 8L))
                .build();

        Driver driver = DriverMapper.toEntity(dto);

        assertNotNull(driver);
        assertEquals("Ivan", driver.getFirstName());
        assertEquals("Ivanov", driver.getLastName());
        assertEquals("+359888123456", driver.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), driver.getSalary());
    }

    @Test
    public void givenDriverDtoWithQualificationIds_whenToEntity_thenLeaveAssociationsUnset() {
        DriverDto dto = DriverDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .salary(new BigDecimal("2500.50"))
                .qualificationIds(Set.of(7L, 8L))
                .build();

        Driver driver = DriverMapper.toEntity(dto);

        assertNull(driver.getTransportCompany());

        assertNotNull(driver.getQualifications());
        assertTrue(driver.getQualifications().isEmpty());

        assertNotNull(driver.getTrips());
        assertTrue(driver.getTrips().isEmpty());
    }

    @Test
    public void givenDriverWithMultipleQualifications_whenToDto_thenMapAllFields() {
        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Qualification hazmat = new Qualification();
        hazmat.setId(8L);
        hazmat.setName("HAZMAT");

        Qualification tanker = new Qualification();
        tanker.setId(13L);
        tanker.setName("TANKER_TRANSPORT");

        Driver driver = new Driver();
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));
        driver.setQualifications(Set.of(category, hazmat, tanker));

        DriverDto dto = DriverMapper.toDto(driver);

        assertNotNull(dto);
        assertEquals("Ivan", dto.getFirstName());
        assertEquals("Ivanov", dto.getLastName());
        assertEquals("+359888123456", dto.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), dto.getSalary());
        assertEquals(Set.of(7L, 8L, 13L), dto.getQualificationIds());
    }

    @Test
    public void givenDriverWithQualifications_whenDtoIdsChange_thenDriverQualificationsRemainUnchanged() {
        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Qualification hazmat = new Qualification();
        hazmat.setId(8L);
        hazmat.setName("HAZMAT");

        Driver driver = new Driver();
        driver.setQualifications(new HashSet<>(Set.of(category, hazmat)));

        DriverDto dto = DriverMapper.toDto(driver);

        assertEquals(Set.of(7L, 8L), dto.getQualificationIds());

        dto.getQualificationIds().remove(8L);
        dto.getQualificationIds().add(13L);

        assertEquals(Set.of(7L, 13L), dto.getQualificationIds());
        assertEquals(Set.of(category, hazmat), driver.getQualifications());
    }

    @Test
    public void givenDriverWithCompanyAndQualifications_whenToResponseDto_thenMapAllFields() {
        TransportCompany company = TransportCompany.builder()
                .name("Sofia Transport")
                .build();
        company.setId(5L);

        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Qualification hazmat = new Qualification();
        hazmat.setId(8L);
        hazmat.setName("HAZMAT");

        Driver driver = new Driver();
        driver.setId(12L);
        driver.setFirstName("Ivan");
        driver.setLastName("Ivanov");
        driver.setPhoneNumber("+359888123456");
        driver.setSalary(new BigDecimal("2500.50"));
        driver.setTransportCompany(company);
        driver.setQualifications(Set.of(category, hazmat));

        DriverResponseDto dto = DriverMapper.toResponseDto(driver);

        Set<QualificationResponseDto> expectedQualifications = Set.of(
                new QualificationResponseDto(7L, "CATEGORY_C"),
                new QualificationResponseDto(8L, "HAZMAT")
        );

        assertNotNull(dto);
        assertEquals(12L, dto.getId());
        assertEquals("Ivan", dto.getFirstName());
        assertEquals("Ivanov", dto.getLastName());
        assertEquals("+359888123456", dto.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), dto.getSalary());
        assertEquals(5L, dto.getTransportCompanyId());
        assertEquals("Sofia Transport", dto.getTransportCompanyName());
        assertEquals(expectedQualifications, dto.getQualifications());
    }

    @Test
    public void givenDriverWithQualifications_whenToResponseDto_thenQualificationsAreUnmodifiable() {
        TransportCompany company = TransportCompany.builder()
                .name("Sofia Transport")
                .build();
        company.setId(5L);

        Qualification category = new Qualification();
        category.setId(7L);
        category.setName("CATEGORY_C");

        Driver driver = new Driver();
        driver.setTransportCompany(company);
        driver.setQualifications(new HashSet<>(Set.of(category)));

        DriverResponseDto dto = DriverMapper.toResponseDto(driver);

        Set<QualificationResponseDto> qualifications = dto.getQualifications();

        QualificationResponseDto additional =
                new QualificationResponseDto(8L, "HAZMAT");

        assertThrows(UnsupportedOperationException.class,
                () -> qualifications.add(additional));

        assertThrows(UnsupportedOperationException.class,
                qualifications::clear);

        assertEquals(
                Set.of(new QualificationResponseDto(7L, "CATEGORY_C")),
                dto.getQualifications()
        );
    }
}