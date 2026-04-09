package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ValidationException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ApplianceMapper {
    @Mapping(source = "manufacturer.id", target = "manufacturerId")
    @Mapping(source = "manufacturer.name", target = "manufacturerName")
    ApplianceDTO toDto(Appliance appliance);

    default Appliance toEntity(ApplianceDTO applianceDTO, Manufacturer manufacturer){
        return Appliance.builder()
                .id(applianceDTO.getId())
                .name(applianceDTO.getName())
                .model(applianceDTO.getModel())
                .description(applianceDTO.getDescription())
                .characteristic(applianceDTO.getCharacteristic())
                .power(applianceDTO.getPower())
                .price(applianceDTO.getPrice())
                .category(parseCategory(applianceDTO.getCategory()))
                .powerType(parsePowerType(applianceDTO.getPowerType()))
                .manufacturer(manufacturer)
                .build();
    }

    default Category parseCategory(String value) {
        try {
            return Category.valueOf(value.toUpperCase());
        } catch (Exception e) {
            throw new ValidationException("powerType.invalid", value);
        }
    }

    default PowerType parsePowerType(String value) {
        try {
            return PowerType.valueOf(value.toUpperCase());
        } catch (Exception e) {
            throw new ValidationException("powerType.invalid", value);
        }
    }

}
