package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import org.springframework.data.domain.Page;

public interface ClientService {

    void registerClient (ClientDTO client, String password, String card);
    void updateClientProfile(ClientDTO client);
    void removeClient(ClientDTO client);
    ClientDTO getClientById (Long id);
    ClientDTO getClientByEmail (String email);
    boolean existClient (Long id);

    Page<ClientDTO> getAllClient(int page, int size, String sort);
}
