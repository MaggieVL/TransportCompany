package org.example.service.impl;

import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import org.example.configuration.BaseIntegrationTest;
import org.example.dto.ClientDto;
import org.example.dto.ClientResponseDto;
import org.example.entity.Client;
import org.example.entity.TransportCompany;
import org.example.service.ClientService;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientServiceImplTest extends BaseIntegrationTest {

    private final ClientService clientService = new ClientServiceImpl();

    @Test
    public void givenValidClientDtoAndExistingCompany_whenCreateClient_thenClientIsCreatedAndLinked() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        ClientDto dto = ClientDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888111222")
                .email("ivan@example.com")
                .build();

        ClientResponseDto responseDto =
                clientService.createClient(company.getId(), dto);

        assertNotNull(responseDto);
        assertTrue(responseDto.getId() > 0);
        assertEquals(dto.getFirstName(), responseDto.getFirstName());
        assertEquals(dto.getLastName(), responseDto.getLastName());
        assertEquals(dto.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(dto.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, responseDto.getId());

            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(clientFound);
            assertNotNull(companyFound);

            assertEquals(responseDto.getId(), clientFound.getId());
            assertEquals(dto.getFirstName(), clientFound.getFirstName());
            assertEquals(dto.getLastName(), clientFound.getLastName());
            assertEquals(dto.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(dto.getEmail(), clientFound.getEmail());

            assertTrue(companyFound.getClients().contains(clientFound));
            assertTrue(clientFound.getTransportCompanies().contains(companyFound));
        }
    }

    @Test
    public void givenInvalidClientDto_whenCreateClient_thenConstraintViolationException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        ClientDto dto = ClientDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888111222")
                .email("invalid-email")
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.createClient(company.getId(), dto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals("Email must be valid!",
                exception.getConstraintViolations().iterator().next().getMessage());

        try (Session session = sessionFactory.openSession()) {
            Long clientCount = session.createQuery(
                            "SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

            Long personCount = session.createQuery(
                            "SELECT COUNT(p) FROM Person p", Long.class)
                    .getSingleResult();

            assertEquals(0L, clientCount);
            assertEquals(0L, personCount);
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenCreateClient_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        ClientDto dto = ClientDto.builder()
                .firstName("Ivan")
                .lastName("Ivanov")
                .phoneNumber("+359888111222")
                .email("ivan@example.com")
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.createClient(nonExistingCompanyId, dto);
                    }
                }
        );

        assertEquals("Transport company with id " + nonExistingCompanyId +
                " does not exist!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Long clientCount = session.createQuery(
                            "SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

            Long personCount = session.createQuery(
                            "SELECT COUNT(p) FROM Person p", Long.class)
                    .getSingleResult();

            assertEquals(0L, clientCount);
            assertEquals(0L, personCount);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "+359888111222, peter@example.com, Person with this phone number already exists!",
            "+359888333444, ivan@example.com, Client with this email already exists!"
    })
    public void givenDuplicatePhoneNumberOrEmail_whenCreateClient_thenIllegalArgumentException(
            String phoneNumber, String email, String expectedMessage) {

        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client existingClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(
                company.getId(), existingClient.getId());

        ClientDto dto = ClientDto.builder()
                .firstName("Peter")
                .lastName("Petrov")
                .phoneNumber(phoneNumber)
                .email(email)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.createClient(company.getId(), dto);
                    }
                }
        );

        assertEquals(expectedMessage, exception.getMessage());
        assertInstanceOf(PersistenceException.class, exception.getCause());

        try (Session session = sessionFactory.openSession()) {
            Long clientCount = session.createQuery(
                            "SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

            Long personCount = session.createQuery(
                            "SELECT COUNT(p) FROM Person p", Long.class)
                    .getSingleResult();

            assertEquals(1L, clientCount);
            assertEquals(1L, personCount);

            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(companyFound);
            assertEquals(1, companyFound.getClients().size());
            assertEquals(existingClient.getId(),
                    companyFound.getClients().iterator().next().getId());
        }
    }

    @Test
    public void givenExistingClientId_whenGetClientById_thenReturnClientResponseDto() {
        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        ClientResponseDto responseDto = clientService.getClientById(client.getId());

        assertNotNull(responseDto);
        assertEquals(client.getId(), responseDto.getId());
        assertEquals(client.getFirstName(), responseDto.getFirstName());
        assertEquals(client.getLastName(), responseDto.getLastName());
        assertEquals(client.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(client.getEmail(), responseDto.getEmail());
    }

    @Test
    public void givenNonExistingClientId_whenGetClientById_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.getClientById(nonExistingClientId);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());
    }

    @Test
    public void givenTwoClients_whenGetAllClients_thenReturnAllClientResponseDtos() {
        Client firstClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        Client secondClient = testDataFactory.persistClient(
                "Peter", "Petrov", "+359888333444", "peter@example.com");

        List<ClientResponseDto> clients = clientService.getAllClients();

        assertEquals(2, clients.size());

        clients.sort(Comparator.comparing(ClientResponseDto::getFirstName));

        ClientResponseDto firstClientDto = clients.getFirst();
        ClientResponseDto secondClientDto = clients.getLast();

        assertEquals(firstClient.getId(), firstClientDto.getId());
        assertEquals(firstClient.getFirstName(), firstClientDto.getFirstName());
        assertEquals(firstClient.getLastName(), firstClientDto.getLastName());
        assertEquals(firstClient.getPhoneNumber(), firstClientDto.getPhoneNumber());
        assertEquals(firstClient.getEmail(), firstClientDto.getEmail());

        assertEquals(secondClient.getId(), secondClientDto.getId());
        assertEquals(secondClient.getFirstName(), secondClientDto.getFirstName());
        assertEquals(secondClient.getLastName(), secondClientDto.getLastName());
        assertEquals(secondClient.getPhoneNumber(), secondClientDto.getPhoneNumber());
        assertEquals(secondClient.getEmail(), secondClientDto.getEmail());
    }

    @Test
    public void givenNoClients_whenGetAllClients_thenReturnEmptyList() {
        List<ClientResponseDto> clients = clientService.getAllClients();

        assertNotNull(clients);
        assertTrue(clients.isEmpty());
    }

    @Test
    public void givenTwoCompaniesWithDifferentClients_whenGetClientsByTransportCompanyId_thenReturnOnlyCompanyClients() {
        TransportCompany firstCompany = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = testDataFactory.persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client firstClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        Client secondClient = testDataFactory.persistClient(
                "Peter", "Petrov", "+359888333444", "peter@example.com");

        Client thirdClient = testDataFactory.persistClient(
                "Maria", "Ivanova", "+359888555666", "maria@example.com");

        testDataFactory.linkClientToTransportCompany(firstCompany.getId(), firstClient.getId());
        testDataFactory.linkClientToTransportCompany(firstCompany.getId(), secondClient.getId());
        testDataFactory.linkClientToTransportCompany(secondCompany.getId(), thirdClient.getId());

        List<ClientResponseDto> clients =
                clientService.getClientsByTransportCompanyId(firstCompany.getId());

        assertEquals(2, clients.size());

        clients.sort(Comparator.comparing(ClientResponseDto::getFirstName));

        ClientResponseDto firstClientDto = clients.getFirst();
        ClientResponseDto secondClientDto = clients.getLast();

        assertEquals(firstClient.getId(), firstClientDto.getId());
        assertEquals(firstClient.getFirstName(), firstClientDto.getFirstName());
        assertEquals(firstClient.getLastName(), firstClientDto.getLastName());
        assertEquals(firstClient.getPhoneNumber(), firstClientDto.getPhoneNumber());
        assertEquals(firstClient.getEmail(), firstClientDto.getEmail());

        assertEquals(secondClient.getId(), secondClientDto.getId());
        assertEquals(secondClient.getFirstName(), secondClientDto.getFirstName());
        assertEquals(secondClient.getLastName(), secondClientDto.getLastName());
        assertEquals(secondClient.getPhoneNumber(), secondClientDto.getPhoneNumber());
        assertEquals(secondClient.getEmail(), secondClientDto.getEmail());
    }

    @Test
    public void givenCompanyWithoutClients_whenGetClientsByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        List<ClientResponseDto> clients =
                clientService.getClientsByTransportCompanyId(company.getId());

        assertNotNull(clients);
        assertTrue(clients.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenGetClientsByTransportCompanyId_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.getClientsByTransportCompanyId(nonExistingCompanyId);
                    }
                }
        );

        assertEquals("Transport company with id " + nonExistingCompanyId +
                " does not exist!", exception.getMessage());
    }

    @Test
    public void givenExistingClientAndValidDto_whenUpdateClient_thenClientIsUpdated() {
        Client originalClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        ClientDto updatedDto = ClientDto.builder()
                .firstName("Peter")
                .lastName("Petrov")
                .phoneNumber("+359888333444")
                .email("peter@example.com")
                .build();

        ClientResponseDto responseDto =
                clientService.updateClient(originalClient.getId(), updatedDto);

        assertNotNull(responseDto);
        assertEquals(originalClient.getId(), responseDto.getId());
        assertEquals(updatedDto.getFirstName(), responseDto.getFirstName());
        assertEquals(updatedDto.getLastName(), responseDto.getLastName());
        assertEquals(updatedDto.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(updatedDto.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            assertNotNull(clientFound);
            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(updatedDto.getFirstName(), clientFound.getFirstName());
            assertEquals(updatedDto.getLastName(), clientFound.getLastName());
            assertEquals(updatedDto.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(updatedDto.getEmail(), clientFound.getEmail());
        }
    }

    @Test
    public void givenNonExistingClientId_whenUpdateClient_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        ClientDto updatedDto = ClientDto.builder()
                .firstName("Peter")
                .lastName("Petrov")
                .phoneNumber("+359888333444")
                .email("peter@example.com")
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.updateClient(nonExistingClientId, updatedDto);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());
    }

    @Test
    public void givenInvalidClientDto_whenUpdateClient_thenConstraintViolationException() {
        Client originalClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        ClientDto updatedDto = ClientDto.builder()
                .firstName("Peter")
                .lastName("Petrov")
                .phoneNumber("+359888333444")
                .email("invalid-email")
                .build();

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.updateClient(originalClient.getId(), updatedDto);
                    }
                }
        );

        assertEquals(1, exception.getConstraintViolations().size());
        assertEquals("Email must be valid!",
                exception.getConstraintViolations().iterator().next().getMessage());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            assertNotNull(clientFound);
            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(originalClient.getFirstName(), clientFound.getFirstName());
            assertEquals(originalClient.getLastName(), clientFound.getLastName());
            assertEquals(originalClient.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(originalClient.getEmail(), clientFound.getEmail());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "+359888333444, updated@example.com, Person with this phone number already exists!",
            "+359888555666, peter@example.com, Client with this email already exists!"
    })
    public void givenDuplicatePhoneNumberOrEmail_whenUpdateClient_thenIllegalArgumentException(
            String phoneNumber, String email, String expectedMessage) {

        Client originalClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.persistClient(
                "Peter", "Petrov", "+359888333444", "peter@example.com");

        ClientDto updatedDto = ClientDto.builder()
                .firstName("Georgi")
                .lastName("Georgiev")
                .phoneNumber(phoneNumber)
                .email(email)
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.updateClient(originalClient.getId(), updatedDto);
                    }
                }
        );

        assertEquals(expectedMessage, exception.getMessage());
        assertInstanceOf(PersistenceException.class, exception.getCause());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            assertNotNull(clientFound);
            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(originalClient.getFirstName(), clientFound.getFirstName());
            assertEquals(originalClient.getLastName(), clientFound.getLastName());
            assertEquals(originalClient.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(originalClient.getEmail(), clientFound.getEmail());
        }
    }

    @Test
    public void givenUnchangedUniqueFields_whenUpdateClient_thenClientIsUpdated() {
        Client originalClient = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        ClientDto updatedDto = ClientDto.builder()
                .firstName("Peter")
                .lastName("Petrov")
                .phoneNumber(originalClient.getPhoneNumber())
                .email(originalClient.getEmail())
                .build();

        ClientResponseDto responseDto =
                clientService.updateClient(originalClient.getId(), updatedDto);

        assertNotNull(responseDto);
        assertEquals(originalClient.getId(), responseDto.getId());
        assertEquals(updatedDto.getFirstName(), responseDto.getFirstName());
        assertEquals(updatedDto.getLastName(), responseDto.getLastName());
        assertEquals(originalClient.getPhoneNumber(), responseDto.getPhoneNumber());
        assertEquals(originalClient.getEmail(), responseDto.getEmail());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            assertNotNull(clientFound);
            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(updatedDto.getFirstName(), clientFound.getFirstName());
            assertEquals(updatedDto.getLastName(), clientFound.getLastName());
            assertEquals(originalClient.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(originalClient.getEmail(), clientFound.getEmail());
        }
    }

    @Test
    public void givenExistingClient_whenAddClientToTransportCompany_thenClientIsLinkedToBothCompanies() {
        TransportCompany firstCompany = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = testDataFactory.persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(firstCompany.getId(), client.getId());

        clientService.addClientToTransportCompany(secondCompany.getId(), client.getId());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            TransportCompany firstCompanyFound =
                    session.find(TransportCompany.class, firstCompany.getId());

            TransportCompany secondCompanyFound =
                    session.find(TransportCompany.class, secondCompany.getId());

            assertNotNull(clientFound);
            assertNotNull(firstCompanyFound);
            assertNotNull(secondCompanyFound);

            assertEquals(2, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(firstCompanyFound));
            assertTrue(clientFound.getTransportCompanies().contains(secondCompanyFound));

            assertTrue(firstCompanyFound.getClients().contains(clientFound));
            assertTrue(secondCompanyFound.getClients().contains(clientFound));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true, Transport company with id 999 does not exist!",
            "false, Client with id 999 does not exist!"
    })
    public void givenNonExistingCompanyOrClient_whenAddClientToTransportCompany_thenIllegalArgumentException(
            boolean missingCompany, String expectedMessage) {

        long nonExistingId = 999L;

        long companyId;
        long clientId;

        if (missingCompany) {
            Client client = testDataFactory.persistClient(
                    "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

            companyId = nonExistingId;
            clientId = client.getId();
        } else {
            TransportCompany company = testDataFactory.persistTransportCompany(
                    "Fast Transport", "+359888123456", "fast@example.com");

            companyId = company.getId();
            clientId = nonExistingId;
        }

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.addClientToTransportCompany(companyId, clientId);
                    }
                }
        );

        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    public void givenAlreadyLinkedClient_whenAddClientToTransportCompany_thenIllegalArgumentException() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(company.getId(), client.getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.addClientToTransportCompany(company.getId(), client.getId());
                    }
                }
        );

        assertEquals("Client with id " + client.getId() +
                " already belongs to transport company with id " +
                company.getId() + "!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            Client clientFound = session.find(Client.class, client.getId());

            assertNotNull(companyFound);
            assertNotNull(clientFound);

            assertEquals(1, companyFound.getClients().size());
            assertTrue(companyFound.getClients().contains(clientFound));

            assertEquals(1, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(companyFound));
        }
    }

    @Test
    public void givenClientLinkedToTwoCompanies_whenRemoveClientFromTransportCompany_thenOtherAssociationIsPreserved() {
        TransportCompany firstCompany = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = testDataFactory.persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(firstCompany.getId(), client.getId());
        testDataFactory.linkClientToTransportCompany(secondCompany.getId(), client.getId());

        clientService.removeClientFromTransportCompany(firstCompany.getId(), client.getId());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            TransportCompany firstCompanyFound =
                    session.find(TransportCompany.class, firstCompany.getId());

            TransportCompany secondCompanyFound =
                    session.find(TransportCompany.class, secondCompany.getId());

            assertNotNull(clientFound);
            assertNotNull(firstCompanyFound);
            assertNotNull(secondCompanyFound);

            assertEquals(1, clientFound.getTransportCompanies().size());
            assertFalse(clientFound.getTransportCompanies().contains(firstCompanyFound));
            assertTrue(clientFound.getTransportCompanies().contains(secondCompanyFound));

            assertTrue(firstCompanyFound.getClients().isEmpty());
            assertEquals(1, secondCompanyFound.getClients().size());
            assertTrue(secondCompanyFound.getClients().contains(clientFound));
        }
    }

    @Test
    public void givenUnlinkedClient_whenRemoveClientFromTransportCompany_thenIllegalArgumentException() {
        TransportCompany firstCompany = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = testDataFactory.persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(firstCompany.getId(), client.getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.removeClientFromTransportCompany(
                                secondCompany.getId(), client.getId());
                    }
                }
        );

        assertEquals("Client with id " + client.getId() +
                " does not belong to transport company with id " +
                secondCompany.getId() + "!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            TransportCompany firstCompanyFound =
                    session.find(TransportCompany.class, firstCompany.getId());

            TransportCompany secondCompanyFound =
                    session.find(TransportCompany.class, secondCompany.getId());

            assertNotNull(clientFound);
            assertNotNull(firstCompanyFound);
            assertNotNull(secondCompanyFound);

            assertEquals(1, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(firstCompanyFound));
            assertFalse(clientFound.getTransportCompanies().contains(secondCompanyFound));

            assertTrue(firstCompanyFound.getClients().contains(clientFound));
            assertTrue(secondCompanyFound.getClients().isEmpty());
        }
    }

    @Test
    public void givenClientLinkedToOneCompany_whenRemoveClientFromTransportCompany_thenClientIsPreserved() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(company.getId(), client.getId());

        clientService.removeClientFromTransportCompany(company.getId(), client.getId());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(clientFound);
            assertNotNull(companyFound);

            assertEquals(client.getId(), clientFound.getId());
            assertEquals(client.getFirstName(), clientFound.getFirstName());
            assertEquals(client.getLastName(), clientFound.getLastName());
            assertEquals(client.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(client.getEmail(), clientFound.getEmail());

            assertTrue(clientFound.getTransportCompanies().isEmpty());
            assertTrue(companyFound.getClients().isEmpty());
        }
    }

    @Test
    public void givenExistingClientWithoutAssociations_whenDeleteClient_thenClientIsDeleted() {
        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        clientService.deleteClient(client.getId());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            assertNull(clientFound);

            Long clientCount = session.createQuery(
                            "SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

            Long personCount = session.createQuery(
                            "SELECT COUNT(p) FROM Person p", Long.class)
                    .getSingleResult();

            assertEquals(0L, clientCount);
            assertEquals(0L, personCount);
        }
    }

    @Test
    public void givenNonExistingClientId_whenDeleteClient_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.deleteClient(nonExistingClientId);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());
    }

    @Test
    public void givenClientLinkedToCompany_whenDeleteClient_thenTransactionIsRolledBack() {
        TransportCompany company = testDataFactory.persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = testDataFactory.persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        testDataFactory.linkClientToTransportCompany(company.getId(), client.getId());

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        clientService.deleteClient(client.getId());
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23503", ((SQLException) cause).getSQLState());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(clientFound);
            assertNotNull(companyFound);

            assertEquals(1, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(companyFound));

            assertEquals(1, companyFound.getClients().size());
            assertTrue(companyFound.getClients().contains(clientFound));
        }
    }
}