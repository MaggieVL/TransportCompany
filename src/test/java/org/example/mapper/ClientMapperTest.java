package org.example.mapper;

import org.example.dto.ClientDto;
import org.example.entity.Client;
import org.junit.jupiter.api.Test;
import org.example.dto.ClientResponseDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ClientMapperTest {

    @Test
    public void givenClientDto_whenToEntity_thenReturnClient() {
        ClientDto dto = ClientDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888123456")
                .email("ivan@example.com")
                .build();

        Client client = ClientMapper.toEntity(dto);

        assertNotNull(client);
        assertEquals(dto.getFirstName(), client.getFirstName());
        assertEquals(dto.getLastName(), client.getLastName());
        assertEquals(dto.getPhoneNumber(), client.getPhoneNumber());
        assertEquals(dto.getEmail(), client.getEmail());
    }

    @Test
    public void givenClient_whenToDto_thenReturnClientDto() {
        Client client = new Client();

        client.setFirstName("Ivan");
        client.setLastName("Ivanov");
        client.setPhoneNumber("+359888123456");
        client.setEmail("ivan@example.com");

        ClientDto dto = ClientMapper.toDto(client);

        assertNotNull(dto);
        assertEquals(client.getFirstName(), dto.getFirstName());
        assertEquals(client.getLastName(), dto.getLastName());
        assertEquals(client.getPhoneNumber(), dto.getPhoneNumber());
        assertEquals(client.getEmail(), dto.getEmail());
    }

    @Test
    public void givenClient_whenToResponseDto_thenReturnClientResponseDto() {
        Client client = new Client();

        client.setId(1L);
        client.setFirstName("Ivan");
        client.setLastName("Ivanov");
        client.setPhoneNumber("+359888123456");
        client.setEmail("ivan@example.com");

        ClientResponseDto responseDto = ClientMapper.toResponseDto(client);

        assertNotNull(responseDto);
        assertEquals(client.getId(), responseDto.getId());
        assertEquals(client.getFirstName(), responseDto.getFirstName());
        assertEquals(client.getLastName(), responseDto.getLastName());
        assertEquals(client.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(client.getEmail(), responseDto.getEmail());
    }
}