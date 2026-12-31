package org.example.service;

import org.example.dto.ClientDto;
import org.example.dto.ClientResponseDto;

import java.util.List;

public interface ClientService {

    ClientResponseDto createClient(long transportCompanyId, ClientDto dto);

    ClientResponseDto getClientById(long id);

    List<ClientResponseDto> getAllClients();

    List<ClientResponseDto> getClientsByTransportCompanyId(long transportCompanyId);

    ClientResponseDto updateClient(long id, ClientDto dto);

    void addClientToTransportCompany(long transportCompanyId, long clientId);

    void removeClientFromTransportCompany(long transportCompanyId, long clientId);

    void deleteClient(long id);
}