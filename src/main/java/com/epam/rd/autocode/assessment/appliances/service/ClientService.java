package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;

import java.util.List;

public interface ClientService {

    void registerClient (Client client);
    void updateClientProfile(Client client);
    void removeClient(Client client);
    Client getClientById (Long id);
    Client getClientByEmail (String email);
    boolean existClient (Long id);

    List<Client> getAllClient();
}
