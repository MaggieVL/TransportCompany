package org.example.service.impl;

import org.example.dao.TransportCompanyDao;
import org.example.dto.ClientDto;
import org.example.dto.ClientResponseDto;
import org.example.service.ClientService;

import jakarta.persistence.PersistenceException;
import org.example.dao.ClientDao;
import org.example.entity.Client;
import org.example.exception.DatabaseExceptionHandler;
import org.example.mapper.ClientMapper;
import org.example.util.ValidationUtil;

import java.util.List;

public class ClientServiceImpl implements ClientService {
    @Override
    public ClientResponseDto createClient(long transportCompanyId, ClientDto dto) {
        ValidationUtil.validate(dto);

        Client client = ClientMapper.toEntity(dto);

        try {
            ClientDao.save(transportCompanyId, client);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return ClientMapper.toResponseDto(client);
    }

    @Override
    public ClientResponseDto getClientById(long id) {
        Client client = ClientDao.findById(id);

        if (client == null) {
            throw new IllegalArgumentException(
                    "Client with id " + id + " does not exist!");
        }

        return ClientMapper.toResponseDto(client);
    }

    @Override
    public List<ClientResponseDto> getAllClients() {
        return ClientDao.findAll();
    }

    @Override
    public List<ClientResponseDto> getClientsByTransportCompanyId(long transportCompanyId) {
        if (TransportCompanyDao.findById(transportCompanyId) == null) {
            throw new IllegalArgumentException(
                    "Transport company with id " + transportCompanyId + " does not exist!");
        }

        return ClientDao.findByTransportCompanyId(transportCompanyId);
    }

    @Override
    public ClientResponseDto updateClient(long id, ClientDto dto) {
        ValidationUtil.validate(dto);

        Client client = ClientMapper.toEntity(dto);

        try {
            ClientDao.update(id, client);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return getClientById(id);
    }

    @Override
    public void addClientToTransportCompany(long transportCompanyId, long clientId) {
        try {
            ClientDao.addToTransportCompany(transportCompanyId, clientId);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    // Removes the association between a client and a transport company
// without deleting the client.
// TODO: Clarify whether a client can exist without any associated
// transport companies after consulting the lecturer.
    @Override
    public void removeClientFromTransportCompany(long transportCompanyId, long clientId) {
        try {
            ClientDao.removeFromTransportCompany(transportCompanyId, clientId);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    // Currently performs physical deletion of the client.
// TODO: Clarify the deletion strategy after consulting the lecturer.
    @Override
    public void deleteClient(long id) {
        try {
            ClientDao.deleteById(id);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }
}
