package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", uses = {OrderRowMapper.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrderMapper {
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.name", target = "employeeName")
    @Mapping(source = "client.id", target = "clientId")
    @Mapping(source = "client.name", target = "clientName")
    @Mapping(source = "orderRowSet", target = "orderRows")
    @Mapping(target = "amount", ignore = true)
    OrderDTO toDto(Orders order);

    @AfterMapping
    default void calculateAmount(Orders order, @MappingTarget OrderDTO dto) {
        if (order.getOrderRowSet() == null) {
            dto.setAmount(BigDecimal.ZERO);
            return;
        }

        dto.setAmount(
                order.getOrderRowSet().stream()
                .map(row -> row.getAmount().multiply(BigDecimal.valueOf(row.getNumber())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

}
