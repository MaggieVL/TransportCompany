package org.example.service.impl;

import org.example.dto.TransportCompanyDto;
import org.example.dto.TransportCompanyResponseDto;
import org.example.service.TransportCompanyService;
import org.example.util.ValidationUtil;

import jakarta.persistence.PersistenceException;
import org.example.dao.TransportCompanyDao;
import org.example.entity.TransportCompany;
import org.example.exception.DatabaseExceptionHandler;
import org.example.mapper.TransportCompanyMapper;
import org.example.util.ValidationUtil;

import java.util.List;

public class TransportCompanyServiceImpl implements TransportCompanyService {
    @Override
    public TransportCompanyResponseDto createTransportCompany(TransportCompanyDto dto) {
        ValidationUtil.validate(dto);

        TransportCompany company = TransportCompanyMapper.toEntity(dto);

        try {
            TransportCompanyDao.save(company);

            return TransportCompanyMapper.toResponseDto(company);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }

    @Override
    public TransportCompanyResponseDto getTransportCompanyById(long id) {
        TransportCompany company = TransportCompanyDao.findById(id);

        if (company == null) {
            throw new IllegalArgumentException(
                    "Transport company with id " + id + " does not exist!");
        }

        return TransportCompanyMapper.toResponseDto(company);
    }

    @Override
    public List<TransportCompanyResponseDto> getAllTransportCompanies() {
        return TransportCompanyDao.findAll();
    }

    @Override
    public TransportCompanyResponseDto updateTransportCompany(
            long id, TransportCompanyDto dto) {

        ValidationUtil.validate(dto);

        TransportCompany company = TransportCompanyMapper.toEntity(dto);

        try {
            TransportCompanyDao.update(id, company);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }

        return getTransportCompanyById(id);
    }

    /*
     * Currently performs a hard delete of the transport company.
     * Foreign key constraints prevent deletion if the company has
     * associated drivers, vehicles or trips. Associated clients are preserved.
     *
     * TODO: Discuss the deletion strategy (hard delete vs. soft delete)
     * with the instructor, taking into account the preservation of trip history.
     */
    @Override
    public void deleteTransportCompany(long id) {
        try {
            TransportCompanyDao.deleteById(id);
        } catch (PersistenceException e) {
            throw DatabaseExceptionHandler.handle(e);
        }
    }
}
