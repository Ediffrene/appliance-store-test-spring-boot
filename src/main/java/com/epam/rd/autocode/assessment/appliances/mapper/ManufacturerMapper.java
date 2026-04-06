package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ManufacturerMapper {
    ManufacturerDTO toDto(Manufacturer manufacturer);

    default Manufacturer toEntity(ManufacturerDTO manufacturerDTO){
        return Manufacturer.builder()
                .id(manufacturerDTO.getId())
                .name(manufacturerDTO.getName())
                .build();
    }

}
