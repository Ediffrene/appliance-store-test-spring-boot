package com.epam.rd.autocode.assessment.appliances.dto;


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
    private Long employeeId;
    private String employeeName;
    private Long clientId;
    private String clientName;
    private Boolean approved;
    private Set<OrderRowDTO> orderRows;
    private BigDecimal amount;
}
