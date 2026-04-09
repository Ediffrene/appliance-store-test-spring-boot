package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.persistence.*;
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
public class ApplianceDTO {
    private Long id;
    @NotBlank(message = "{appliance.name.notblank}")
    private String name;
    @NotBlank(message = "{appliance.model.notblank}")
    private String model;
    private String characteristic;
    private String description;
    @NotNull(message = "{appliance.power.notnull}")
    @Min(value = 1, message = "{appliance.power.min}")
    private Integer power;
    @NotNull(message = "{appliance.price.notnull}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{appliance.price.min}")
    private BigDecimal price;
    @NotBlank(message = "{appliance.category.notblank}")
    private String category;
    private String powerType;
    @NotNull(message = "{appliance.manufacturerId.notnull}")
    private Long manufacturerId;
    private String manufacturerName;
}
