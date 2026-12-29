package org.example.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.TransportCompanyDto;
import org.example.dto.TransportCompanyResponseDto;
import org.example.entity.TransportCompany;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final public class TransportCompanyMapper {

    public static TransportCompany toEntity(TransportCompanyDto dto) {
        return TransportCompany.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .phoneNumber(dto.getPhoneNumber())
                .email(dto.getEmail())
                .build();
    }

    public static TransportCompanyDto toDto(TransportCompany company) {
        return new TransportCompanyDto(
                company.getName(),
                company.getAddress(),
                company.getPhoneNumber(),
                company.getEmail()
        );
    }

    public static TransportCompanyResponseDto toResponseDto(TransportCompany company) {
        return new TransportCompanyResponseDto(
                company.getId(),
                company.getName(),
                company.getAddress(),
                company.getPhoneNumber(),
                company.getEmail()
        );
    }
}
