package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRowDTO {
    private Long id;
    @NotNull(message = "{orderRow.applianceId.notnull}")
    private Long applianceId;
    private String applianceName;
    @NotNull(message = "{orderRow.number.notnull}")
    @Min(value = 1, message = "{orderRow.number.min}")
    private Long number;
    @NotNull(message = "{orderRow.amount.notnull}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{orderRow.amount.min}")
    private BigDecimal amount;
    private Long orderId;
}
