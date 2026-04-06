package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;

import java.util.List;

public interface ClientService {

    void registerClient (ClientDTO client, String password, String card);
    void updateClientProfile(ClientDTO client);
    void removeClient(ClientDTO client);
    ClientDTO getClientById (Long id);
    ClientDTO getClientByEmail (String email);
    boolean existClient (Long id);

    List<ClientDTO> getAllClient();
}
