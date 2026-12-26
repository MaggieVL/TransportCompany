package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
@Getter
@ToString
public class TransportCompanyResponseDto {

    private final long id;

    private final String name;

    private final String address;

    private final String phoneNumber;

    private final String email;

}