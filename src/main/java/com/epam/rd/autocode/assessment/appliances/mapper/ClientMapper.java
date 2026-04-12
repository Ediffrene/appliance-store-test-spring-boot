package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClientMapper {
    @Mapping(source = "card", target = "cardMask", qualifiedByName = "maskCard")
    ClientDTO toDto(Client client);

    @Named("maskCard")
    default String maskCard(String card) {
        if (card == null || card.length() < 4) {
            return card;
        }
        return "**** **** **** " + card.substring(card.length() - 4);
    }

    default Client toEntity(ClientDTO clientDTO){
        return Client.builder()
                .id(clientDTO.getId())
                .name(clientDTO.getName())
                .email(clientDTO.getEmail())
                .build();
    }

}
