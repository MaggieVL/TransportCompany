package org.example.service.impl;

import org.example.configuration.BaseIntegrationTest;
import org.example.service.TransportCompanyService;
import org.example.dto.TransportCompanyDto;
import org.example.dto.TransportCompanyResponseDto;
import org.example.entity.TransportCompany;

import jakarta.validation.ConstraintViolationException;
import org.hibernate.Transaction;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Comparator;
import java.util.List;

import org.hibernate.Session;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransportCompanyServiceImplTest extends BaseIntegrationTest {
    private final TransportCompanyService transportCompanyService =
            new TransportCompanyServiceImpl();

    @Test
    public void givenValidDto_whenCreateTransportCompany_thenCompanyIsSaved() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "office@express.com"
        );

        TransportCompanyResponseDto responseDto =
                transportCompanyService.createTransportCompany(dto);

        assertNotNull(responseDto);
        assertTrue(responseDto.getId() > 0);
        assertEquals(dto.getName(), responseDto.getName());
        assertEquals(dto.getAddress(), responseDto.getAddress());
        assertEquals(dto.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(dto.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, responseDto.getId());

            assertNotNull(companyFound);
            assertEquals(dto.getName(), companyFound.getName());
            assertEquals(dto.getAddress(), companyFound.getAddress());
            assertEquals(dto.getPhoneNumber(), companyFound.getPhoneNumber());
            assertEquals(dto.getEmail(), companyFound.getEmail());
        }
    }

    @Test
    public void givenInvalidDto_whenCreateTransportCompany_thenThrowsConstraintViolationException() {
        TransportCompanyDto dto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "invalid-email"
        );

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.createTransportCompany(dto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals("Invalid email format!",
                exception.getConstraintViolations().iterator().next().getMessage());

        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(tc) FROM TransportCompany tc", Long.class)
                    .getSingleResult();

            assertEquals(0L, count);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Express Transport, +359888654321, office@speed.com, Transport company with this name already exists!",
            "Speed Transport, +359888123456, office@speed.com, Transport company with this phone number already exists!",
            "Speed Transport, +359888654321, office@express.com, Transport company with this email already exists!"
    })
    public void givenDuplicateCompanyData_whenCreateTransportCompany_thenThrowsIllegalArgumentException(
            String name, String phoneNumber, String email, String expectedMessage) {

        TransportCompanyDto originalDto = new TransportCompanyDto(
                "Express Transport",
                "12 Vitosha Blvd, Sofia",
                "+359888123456",
                "office@express.com"
        );

        transportCompanyService.createTransportCompany(originalDto);

        TransportCompanyDto duplicateDto = new TransportCompanyDto(
                name,
                "25 Bulgaria Blvd, Sofia",
                phoneNumber,
                email
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.createTransportCompany(duplicateDto);
                    }
                }
        );

        assertEquals(expectedMessage, exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(tc) FROM TransportCompany tc", Long.class)
                    .getSingleResult();

            assertEquals(1L, count);
        }
    }

    @Test
    public void givenExistingCompanyId_whenGetTransportCompanyById_thenReturnsCompanyDto() {
        TransportCompany company = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(company);
            transaction.commit();
        }

        TransportCompanyResponseDto responseDto =
                transportCompanyService.getTransportCompanyById(company.getId());

        assertNotNull(responseDto);
        assertEquals(company.getId(), responseDto.getId());
        assertEquals(company.getName(), responseDto.getName());
        assertEquals(company.getAddress(), responseDto.getAddress());
        assertEquals(company.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(company.getEmail(), responseDto.getEmail());
    }

    @Test
    public void givenNonExistingCompanyId_whenGetTransportCompanyById_thenThrowsIllegalArgumentException() {
        long id = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.getTransportCompanyById(id);
                    }
                }
        );

        assertEquals("Transport company with id " + id + " does not exist!",
                exception.getMessage());
    }

    @Test
    public void givenTwoCompanies_whenGetAllTransportCompanies_thenReturnsBothCompanyDtos() {
        TransportCompany firstCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        TransportCompany secondCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("25 Bulgaria Blvd, Sofia")
                .phoneNumber("+359888654321")
                .email("office@speed.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(firstCompany);
            session.persist(secondCompany);
            transaction.commit();
        }

        List<TransportCompanyResponseDto> companies =
                transportCompanyService.getAllTransportCompanies();

        assertNotNull(companies);
        assertEquals(2, companies.size());

        companies.sort(Comparator.comparing(TransportCompanyResponseDto::getName));

        TransportCompanyResponseDto firstDto = companies.get(0);
        TransportCompanyResponseDto secondDto = companies.get(1);

        assertEquals(firstCompany.getId(), firstDto.getId());
        assertEquals(firstCompany.getName(), firstDto.getName());
        assertEquals(firstCompany.getAddress(), firstDto.getAddress());
        assertEquals(firstCompany.getPhoneNumber(), firstDto.getPhoneNumber());
        assertEquals(firstCompany.getEmail(), firstDto.getEmail());

        assertEquals(secondCompany.getId(), secondDto.getId());
        assertEquals(secondCompany.getName(), secondDto.getName());
        assertEquals(secondCompany.getAddress(), secondDto.getAddress());
        assertEquals(secondCompany.getPhoneNumber(), secondDto.getPhoneNumber());
        assertEquals(secondCompany.getEmail(), secondDto.getEmail());
    }

    @Test
    public void givenEmptyTable_whenGetAllTransportCompanies_thenReturnsEmptyList() {
        List<TransportCompanyResponseDto> companies =
                transportCompanyService.getAllTransportCompanies();

        assertNotNull(companies);
        assertTrue(companies.isEmpty());
    }

    @Test
    public void givenValidDtoAndExistingCompanyId_whenUpdateTransportCompany_thenCompanyIsUpdated() {
        TransportCompany originalCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(originalCompany);
            transaction.commit();
        }

        TransportCompanyDto updatedDto = new TransportCompanyDto(
                "Speed Transport",
                "25 Bulgaria Blvd, Sofia",
                "+359888654321",
                "office@speed.com"
        );

        TransportCompanyResponseDto responseDto =
                transportCompanyService.updateTransportCompany(
                        originalCompany.getId(), updatedDto);

        assertNotNull(responseDto);
        assertEquals(originalCompany.getId(), responseDto.getId());
        assertEquals(updatedDto.getName(), responseDto.getName());
        assertEquals(updatedDto.getAddress(), responseDto.getAddress());
        assertEquals(updatedDto.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(updatedDto.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, originalCompany.getId());

            assertNotNull(companyFound);
            assertEquals(originalCompany.getId(), companyFound.getId());
            assertEquals(updatedDto.getName(), companyFound.getName());
            assertEquals(updatedDto.getAddress(), companyFound.getAddress());
            assertEquals(updatedDto.getPhoneNumber(), companyFound.getPhoneNumber());
            assertEquals(updatedDto.getEmail(), companyFound.getEmail());
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenUpdateTransportCompany_thenThrowsIllegalArgumentException() {
        long id = 999L;

        TransportCompanyDto updatedDto = new TransportCompanyDto(
                "Speed Transport",
                "25 Bulgaria Blvd, Sofia",
                "+359888654321",
                "office@speed.com"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.updateTransportCompany(id, updatedDto);
                    }
                }
        );

        assertEquals("Transport company with id " + id + " does not exist!",
                exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(tc) FROM TransportCompany tc", Long.class)
                    .getSingleResult();

            assertEquals(0L, count);
        }
    }

    @Test
    public void givenInvalidDto_whenUpdateTransportCompany_thenThrowsConstraintViolationException() {
        TransportCompany originalCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(originalCompany);
            transaction.commit();
        }

        TransportCompanyDto updatedDto = new TransportCompanyDto(
                "Speed Transport",
                "25 Bulgaria Blvd, Sofia",
                "+359888654321",
                "invalid-email"
        );

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.updateTransportCompany(
                                originalCompany.getId(), updatedDto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals("Invalid email format!",
                exception.getConstraintViolations().iterator().next().getMessage());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, originalCompany.getId());

            assertNotNull(companyFound);
            assertEquals(originalCompany.getName(), companyFound.getName());
            assertEquals(originalCompany.getAddress(), companyFound.getAddress());
            assertEquals(originalCompany.getPhoneNumber(), companyFound.getPhoneNumber());
            assertEquals(originalCompany.getEmail(), companyFound.getEmail());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Speed Transport, +359888111222, office@fast.com, Transport company with this name already exists!",
            "Fast Transport, +359888654321, office@fast.com, Transport company with this phone number already exists!",
            "Fast Transport, +359888111222, office@speed.com, Transport company with this email already exists!"
    })
    public void givenDuplicateCompanyData_whenUpdateTransportCompany_thenThrowsIllegalArgumentException(
            String name, String phoneNumber, String email, String expectedMessage) {

        TransportCompany firstCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        TransportCompany secondCompany = TransportCompany.builder()
                .name("Speed Transport")
                .address("25 Bulgaria Blvd, Sofia")
                .phoneNumber("+359888654321")
                .email("office@speed.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(firstCompany);
            session.persist(secondCompany);
            transaction.commit();
        }

        TransportCompanyDto updatedDto = new TransportCompanyDto(
                name,
                "15 Tsar Boris Blvd, Sofia",
                phoneNumber,
                email
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        transportCompanyService.updateTransportCompany(
                                firstCompany.getId(), updatedDto);
                    }
                }
        );

        assertEquals(expectedMessage, exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, firstCompany.getId());

            assertNotNull(companyFound);
            assertEquals(firstCompany.getName(), companyFound.getName());
            assertEquals(firstCompany.getAddress(), companyFound.getAddress());
            assertEquals(firstCompany.getPhoneNumber(), companyFound.getPhoneNumber());
            assertEquals(firstCompany.getEmail(), companyFound.getEmail());
        }
    }

    @Test
    public void givenUnchangedUniqueFields_whenUpdateTransportCompany_thenAddressIsUpdated() {
        TransportCompany originalCompany = TransportCompany.builder()
                .name("Express Transport")
                .address("12 Vitosha Blvd, Sofia")
                .phoneNumber("+359888123456")
                .email("office@express.com")
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(originalCompany);
            transaction.commit();
        }

        TransportCompanyDto updatedDto = new TransportCompanyDto(
                originalCompany.getName(),
                "25 Bulgaria Blvd, Sofia",
                originalCompany.getPhoneNumber(),
                originalCompany.getEmail()
        );

        TransportCompanyResponseDto responseDto =
                transportCompanyService.updateTransportCompany(
                        originalCompany.getId(), updatedDto);

        assertNotNull(responseDto);
        assertEquals(originalCompany.getId(), responseDto.getId());
        assertEquals(originalCompany.getName(), responseDto.getName());
        assertEquals(updatedDto.getAddress(), responseDto.getAddress());
        assertEquals(originalCompany.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(originalCompany.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound = session.find(
                    TransportCompany.class, originalCompany.getId());

            assertNotNull(companyFound);
            assertEquals(originalCompany.getId(), companyFound.getId());
            assertEquals(originalCompany.getName(), companyFound.getName());
            assertEquals(updatedDto.getAddress(), companyFound.getAddress());
            assertEquals(originalCompany.getPhoneNumber(), companyFound.getPhoneNumber());
            assertEquals(originalCompany.getEmail(), companyFound.getEmail());
        }
    }

}