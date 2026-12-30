package org.example.service;

import org.example.dto.TransportCompanyDto;
import org.example.dto.TransportCompanyResponseDto;

import java.util.List;

public interface TransportCompanyService {

    TransportCompanyResponseDto createTransportCompany(TransportCompanyDto dto);
    TransportCompanyResponseDto getTransportCompanyById(long id);
    List<TransportCompanyResponseDto> getAllTransportCompanies();
    TransportCompanyResponseDto updateTransportCompany(long id, TransportCompanyDto dto);
    void deleteTransportCompany(long id);
}
