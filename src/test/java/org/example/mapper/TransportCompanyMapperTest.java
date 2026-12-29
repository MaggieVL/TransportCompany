package org.example.mapper;

import org.example.dto.TransportCompanyDto;
import org.example.dto.TransportCompanyResponseDto;
import org.example.entity.TransportCompany;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TransportCompanyMapperTest {

    @Test
    public void givenTransportCompanyDto_whenToEntity_thenFieldsAreMappedCorrectly() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "office@express.com"
        );

        TransportCompany company = TransportCompanyMapper.toEntity(dto);

        assertNotNull(company);
        assertEquals(dto.getName(), company.getName());
        assertEquals(dto.getAddress(), company.getAddress());
        assertEquals(dto.getPhoneNumber(), company.getPhoneNumber());
        assertEquals(dto.getEmail(), company.getEmail());
    }

    @Test
    public void givenTransportCompany_whenToDto_thenFieldsAreMappedCorrectly() {
        TransportCompany company = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        TransportCompanyDto dto = TransportCompanyMapper.toDto(company);

        assertNotNull(dto);
        assertEquals(company.getName(), dto.getName());
        assertEquals(company.getAddress(), dto.getAddress());
        assertEquals(company.getPhoneNumber(), dto.getPhoneNumber());
        assertEquals(company.getEmail(), dto.getEmail());
    }

    @Test
    public void givenTransportCompany_whenToResponseDto_thenFieldsAreMappedCorrectly() {
        TransportCompany company = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        company.setId(1L);

        TransportCompanyResponseDto responseDto =
                TransportCompanyMapper.toResponseDto(company);

        assertNotNull(responseDto);
        assertEquals(company.getId(), responseDto.getId());
        assertEquals(company.getName(), responseDto.getName());
        assertEquals(company.getAddress(), responseDto.getAddress());
        assertEquals(company.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(company.getEmail(), responseDto.getEmail());
    }
}
