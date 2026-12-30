package org.example.dao;

import org.example.configuration.BaseIntegrationTest;
import org.example.entity.Client;
import org.example.entity.TransportCompany;
import org.hibernate.Session;
import org.hibernate.Transaction;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.function.Executable;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.SQLException;

import org.example.dto.ClientResponseDto;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientDaoTest extends BaseIntegrationTest {

    private TransportCompany persistTransportCompany(
            String name, String phoneNumber, String email) {

        TransportCompany company = TransportCompany.builder()
                .name(name)
                .address("Sofia, Bulgaria")
                .phoneNumber(phoneNumber)
                .email(email)
                .build();

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(company);
            transaction.commit();
        }

        return company;
    }

    private Client persistClient(String firstName, String lastName,
                                 String phoneNumber, String email) {
        Client client = new Client();

        client.setFirstName(firstName);
        client.setLastName(lastName);
        client.setPhoneNumber(phoneNumber);
        client.setEmail(email);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(client);
            transaction.commit();
        }

        return client;
    }

    private void linkClientToTransportCompany(long transportCompanyId, long clientId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            TransportCompany company =
                    session.find(TransportCompany.class, transportCompanyId);

            Client client = session.find(Client.class, clientId);

            company.addClient(client);

            transaction.commit();
        }
    }

    @Test
    public void givenClientAndExistingCompany_whenSave_thenClientIsSavedAndLinked() {
        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = new Client();

        client.setFirstName("Ivan");
        client.setLastName("Ivanov");
        client.setPhoneNumber("+359888654321");
        client.setEmail("ivan@example.com");

        ClientDao.save(company.getId(), client);

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            assertNotNull(clientFound);
            assertTrue(client.getId() > 0);
            assertEquals(client.getId(), clientFound.getId());
            assertEquals(client.getFirstName(), clientFound.getFirstName());
            assertEquals(client.getLastName(), clientFound.getLastName());
            assertEquals(client.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(client.getEmail(), clientFound.getEmail());

            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(companyFound);
            assertEquals(1, companyFound.getClients().size());
            assertTrue(companyFound.getClients().contains(clientFound));

            assertEquals(1, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(companyFound));
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenSave_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        Client client = new Client();

        client.setFirstName("Ivan");
        client.setLastName("Ivanov");
        client.setPhoneNumber("+359888654321");
        client.setEmail("ivan@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.save(nonExistingCompanyId, client);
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
            "+359888654321, peter@example.com",
            "+359888111222, ivan@example.com"
    })
    public void givenDuplicatePhoneNumberOrEmail_whenSave_thenPersistenceException(
            String phoneNumber, String email) {

        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client existingClient = persistClient(
                "Ivan", "Ivanov", "+359888654321", "ivan@example.com");

        linkClientToTransportCompany(company.getId(), existingClient.getId());

        Client client = new Client();

        client.setFirstName("Peter");
        client.setLastName("Petrov");
        client.setPhoneNumber(phoneNumber);
        client.setEmail(email);

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.save(company.getId(), client);
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23505", ((SQLException) cause).getSQLState());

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
    public void givenExistingClientId_whenFindById_thenReturnClient() {
        Client client = persistClient(
                "Ivan", "Ivanov", "+359888654321", "ivan@example.com");

        Client clientFound = ClientDao.findById(client.getId());

        assertNotNull(clientFound);
        assertEquals(client.getId(), clientFound.getId());
        assertEquals(client.getFirstName(), clientFound.getFirstName());
        assertEquals(client.getLastName(), clientFound.getLastName());
        assertEquals(client.getPhoneNumber(), clientFound.getPhoneNumber());
        assertEquals(client.getEmail(), clientFound.getEmail());
    }

    @Test
    public void givenNonExistingClientId_whenFindById_thenReturnNull() {
        long nonExistingClientId = 999L;

        Client clientFound = ClientDao.findById(nonExistingClientId);

        assertNull(clientFound);
    }

    @Test
    public void givenTwoClients_whenFindAll_thenReturnAllClientResponseDtos() {
        Client firstClient = persistClient(
                "Ivan", "Ivanov", "+359888654321", "ivan@example.com");

        Client secondClient = persistClient(
                "Peter", "Petrov", "+359888111222", "peter@example.com");

        List<ClientResponseDto> clients = ClientDao.findAll();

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
    public void givenNoClients_whenFindAll_thenReturnEmptyList() {
        List<ClientResponseDto> clients = ClientDao.findAll();

        assertNotNull(clients);
        assertTrue(clients.isEmpty());
    }

    @Test
    public void givenClientLinkedToTwoCompanies_whenFindAll_thenReturnClientOnlyOnce() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), client.getId());
        linkClientToTransportCompany(secondCompany.getId(), client.getId());

        List<ClientResponseDto> clients = ClientDao.findAll();

        assertEquals(1, clients.size());

        ClientResponseDto clientDto = clients.getFirst();

        assertEquals(client.getId(), clientDto.getId());
        assertEquals(client.getFirstName(), clientDto.getFirstName());
        assertEquals(client.getLastName(), clientDto.getLastName());
        assertEquals(client.getPhoneNumber(), clientDto.getPhoneNumber());
        assertEquals(client.getEmail(), clientDto.getEmail());
    }

    @Test
    public void givenTwoCompaniesWithDifferentClients_whenFindByTransportCompanyId_thenReturnOnlyCompanyClients() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client firstClient = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        Client secondClient = persistClient(
                "Peter", "Petrov", "+359888333444", "peter@example.com");

        Client thirdClient = persistClient(
                "Maria", "Ivanova", "+359888555666", "maria@example.com");

        linkClientToTransportCompany(firstCompany.getId(), firstClient.getId());
        linkClientToTransportCompany(firstCompany.getId(), secondClient.getId());
        linkClientToTransportCompany(secondCompany.getId(), thirdClient.getId());

        List<ClientResponseDto> clients =
                ClientDao.findByTransportCompanyId(firstCompany.getId());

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
    public void givenCompanyWithoutClients_whenFindByTransportCompanyId_thenReturnEmptyList() {
        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        List<ClientResponseDto> clients =
                ClientDao.findByTransportCompanyId(company.getId());

        assertNotNull(clients);
        assertTrue(clients.isEmpty());
    }

    @Test
    public void givenNonExistingCompanyId_whenFindByTransportCompanyId_thenReturnEmptyList() {
        long nonExistingCompanyId = 999L;

        List<ClientResponseDto> clients =
                ClientDao.findByTransportCompanyId(nonExistingCompanyId);

        assertNotNull(clients);
        assertTrue(clients.isEmpty());
    }

    @Test
    public void givenClientLinkedToTwoCompanies_whenFindByTransportCompanyId_thenReturnClientForBothCompanies() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), client.getId());
        linkClientToTransportCompany(secondCompany.getId(), client.getId());

        List<ClientResponseDto> firstCompanyClients =
                ClientDao.findByTransportCompanyId(firstCompany.getId());

        List<ClientResponseDto> secondCompanyClients =
                ClientDao.findByTransportCompanyId(secondCompany.getId());

        assertEquals(1, firstCompanyClients.size());
        assertEquals(1, secondCompanyClients.size());

        assertEquals(client.getId(), firstCompanyClients.getFirst().getId());
        assertEquals(client.getId(), secondCompanyClients.getFirst().getId());
    }

    @Test
    public void givenExistingClient_whenUpdate_thenClientIsUpdated() {
        Client originalClient = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        Client updatedClient = new Client();

        updatedClient.setFirstName("Peter");
        updatedClient.setLastName("Petrov");
        updatedClient.setPhoneNumber("+359888333444");
        updatedClient.setEmail("peter@example.com");

        ClientDao.update(originalClient.getId(), updatedClient);

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            assertNotNull(clientFound);
            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(updatedClient.getFirstName(), clientFound.getFirstName());
            assertEquals(updatedClient.getLastName(), clientFound.getLastName());
            assertEquals(updatedClient.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(updatedClient.getEmail(), clientFound.getEmail());
        }
    }

    @Test
    public void givenNonExistingClientId_whenUpdate_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        Client updatedClient = new Client();

        updatedClient.setFirstName("Peter");
        updatedClient.setLastName("Petrov");
        updatedClient.setPhoneNumber("+359888333444");
        updatedClient.setEmail("peter@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.update(nonExistingClientId, updatedClient);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "+359888333444, updated@example.com",
            "+359888555666, peter@example.com"
    })
    public void givenDuplicatePhoneNumberOrEmail_whenUpdate_thenTransactionIsRolledBack(
            String phoneNumber, String email) {

        Client originalClient = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        Client secondClient = persistClient(
                "Peter", "Petrov", "+359888333444", "peter@example.com");

        Client updatedClient = new Client();

        updatedClient.setFirstName("Georgi");
        updatedClient.setLastName("Georgiev");
        updatedClient.setPhoneNumber(phoneNumber);
        updatedClient.setEmail(email);

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.update(originalClient.getId(), updatedClient);
                    }
                }
        );

        Throwable cause = exception;

        while (cause != null && !(cause instanceof SQLException)) {
            cause = cause.getCause();
        }

        assertTrue(cause instanceof SQLException);
        assertEquals("23505", ((SQLException) cause).getSQLState());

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
    public void givenClientLinkedToTwoCompanies_whenUpdate_thenCompanyAssociationsArePreserved() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client originalClient = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), originalClient.getId());
        linkClientToTransportCompany(secondCompany.getId(), originalClient.getId());

        Client updatedClient = new Client();

        updatedClient.setFirstName("Peter");
        updatedClient.setLastName("Petrov");
        updatedClient.setPhoneNumber("+359888333444");
        updatedClient.setEmail("peter@example.com");

        ClientDao.update(originalClient.getId(), updatedClient);

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, originalClient.getId());

            TransportCompany firstCompanyFound =
                    session.find(TransportCompany.class, firstCompany.getId());

            TransportCompany secondCompanyFound =
                    session.find(TransportCompany.class, secondCompany.getId());

            assertNotNull(clientFound);
            assertNotNull(firstCompanyFound);
            assertNotNull(secondCompanyFound);

            assertEquals(originalClient.getId(), clientFound.getId());
            assertEquals(updatedClient.getFirstName(), clientFound.getFirstName());
            assertEquals(updatedClient.getLastName(), clientFound.getLastName());
            assertEquals(updatedClient.getPhoneNumber(), clientFound.getPhoneNumber());
            assertEquals(updatedClient.getEmail(), clientFound.getEmail());

            assertEquals(2, clientFound.getTransportCompanies().size());
            assertTrue(clientFound.getTransportCompanies().contains(firstCompanyFound));
            assertTrue(clientFound.getTransportCompanies().contains(secondCompanyFound));

            assertTrue(firstCompanyFound.getClients().contains(clientFound));
            assertTrue(secondCompanyFound.getClients().contains(clientFound));
        }
    }

    @Test
    public void givenExistingClient_whenAddToTransportCompany_thenClientIsLinkedWithoutDuplication() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), client.getId());

        ClientDao.addToTransportCompany(secondCompany.getId(), client.getId());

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

            Long clientCount = session.createQuery(
                            "SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

            Long personCount = session.createQuery(
                            "SELECT COUNT(p) FROM Person p", Long.class)
                    .getSingleResult();

            assertEquals(1L, clientCount);
            assertEquals(1L, personCount);
        }
    }

    @Test
    public void givenNonExistingCompanyId_whenAddToTransportCompany_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.addToTransportCompany(nonExistingCompanyId, client.getId());
                    }
                }
        );

        assertEquals("Transport company with id " + nonExistingCompanyId +
                " does not exist!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            assertNotNull(clientFound);
            assertTrue(clientFound.getTransportCompanies().isEmpty());
        }
    }

    @Test
    public void givenNonExistingClientId_whenAddToTransportCompany_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.addToTransportCompany(company.getId(), nonExistingClientId);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(companyFound);
            assertTrue(companyFound.getClients().isEmpty());
        }
    }

    @Test
    public void givenAlreadyLinkedClient_whenAddToTransportCompany_thenIllegalArgumentException() {
        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(company.getId(), client.getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.addToTransportCompany(company.getId(), client.getId());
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
    public void givenClientLinkedToTwoCompanies_whenRemoveFromTransportCompany_thenOtherAssociationIsPreserved() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), client.getId());
        linkClientToTransportCompany(secondCompany.getId(), client.getId());

        ClientDao.removeFromTransportCompany(firstCompany.getId(), client.getId());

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
    public void givenNonExistingCompanyId_whenRemoveFromTransportCompany_thenIllegalArgumentException() {
        long nonExistingCompanyId = 999L;

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.removeFromTransportCompany(nonExistingCompanyId, client.getId());
                    }
                }
        );

        assertEquals("Transport company with id " + nonExistingCompanyId +
                " does not exist!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            Client clientFound = session.find(Client.class, client.getId());

            assertNotNull(clientFound);
            assertTrue(clientFound.getTransportCompanies().isEmpty());
        }
    }

    @Test
    public void givenNonExistingClientId_whenRemoveFromTransportCompany_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.removeFromTransportCompany(company.getId(), nonExistingClientId);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());

        try (Session session = sessionFactory.openSession()) {
            TransportCompany companyFound =
                    session.find(TransportCompany.class, company.getId());

            assertNotNull(companyFound);
            assertTrue(companyFound.getClients().isEmpty());
        }
    }

    @Test
    public void givenUnlinkedClient_whenRemoveFromTransportCompany_thenIllegalArgumentException() {
        TransportCompany firstCompany = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        TransportCompany secondCompany = persistTransportCompany(
                "Express Transport", "+359888654321", "express@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(firstCompany.getId(), client.getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.removeFromTransportCompany(secondCompany.getId(), client.getId());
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
    public void givenClientLinkedToOneCompany_whenRemoveFromTransportCompany_thenClientIsPreserved() {
        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(company.getId(), client.getId());

        ClientDao.removeFromTransportCompany(company.getId(), client.getId());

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
    public void givenExistingClientWithoutAssociations_whenDeleteById_thenClientIsDeleted() {
        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        ClientDao.deleteById(client.getId());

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
    public void givenNonExistingClientId_whenDeleteById_thenIllegalArgumentException() {
        long nonExistingClientId = 999L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.deleteById(nonExistingClientId);
                    }
                }
        );

        assertEquals("Client with id " + nonExistingClientId +
                " does not exist!", exception.getMessage());
    }

    @Test
    public void givenClientLinkedToCompany_whenDeleteById_thenTransactionIsRolledBack() {
        TransportCompany company = persistTransportCompany(
                "Fast Transport", "+359888123456", "fast@example.com");

        Client client = persistClient(
                "Ivan", "Ivanov", "+359888111222", "ivan@example.com");

        linkClientToTransportCompany(company.getId(), client.getId());

        PersistenceException exception = assertThrows(
                PersistenceException.class,
                new Executable() {
                    @Override
                    public void execute() {
                        ClientDao.deleteById(client.getId());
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
