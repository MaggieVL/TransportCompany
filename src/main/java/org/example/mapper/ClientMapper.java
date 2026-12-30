package org.example.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.ClientDto;
import org.example.dto.ClientResponseDto;
import org.example.entity.Client;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClientMapper {

    public static Client toEntity(ClientDto dto) {
        Client client = new Client();

        client.setFirstName(dto.getFirstName());
        client.setLastName(dto.getLastName());
        client.setPhoneNumber(dto.getPhoneNumber());
        client.setEmail(dto.getEmail());

        return client;
    }

    public static ClientDto toDto(Client client) {
        return ClientDto.builder()
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .phoneNumber(client.getPhoneNumber())
                .email(client.getEmail())
                .build();
    }

    public static ClientResponseDto toResponseDto(Client client) {
        return new ClientResponseDto(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getPhoneNumber(),
                client.getEmail()
        );
    }
}