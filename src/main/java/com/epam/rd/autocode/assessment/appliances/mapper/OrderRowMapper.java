package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrderRowMapper {
    @Mapping(source = "appliance.id", target = "applianceId")
    @Mapping(source = "appliance.name", target = "applianceName")
    OrderRowDTO toDto(OrderRow orderRow);
}
