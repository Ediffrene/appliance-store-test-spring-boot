package com.epam.rd.autocode.assessment.appliances.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long id;
    @NotNull(message = "{order.employeeId.notnull}")
    private Long employeeId;
    private String employeeName;
    @NotNull(message = "{order.clientId.notnull}")
    private Long clientId;
    private String clientName;
    private Boolean approved;
    private Boolean paid;
    @NotEmpty(message = "{order.orderRows.notempty}")
    private Set<@Valid OrderRowDTO> orderRows;
    @NotNull(message = "{order.amount.notnull}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{order.amount.min}")
    private BigDecimal amount;
}
