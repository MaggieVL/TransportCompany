package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class ClientResponseDto {
    private final long id;
    private final String firstName;
    private final String lastName;
    private final String phoneNumber;
    private final String email;
}