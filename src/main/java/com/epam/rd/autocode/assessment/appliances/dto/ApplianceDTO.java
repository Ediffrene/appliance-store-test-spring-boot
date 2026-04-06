package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.persistence.*;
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
    private String name;
    private String model;
    private String characteristic;
    private String description;
    private Integer power;
    private BigDecimal price;
    private String category;
    private String powerType;
    private Long manufacturerId;
    private String manufacturerName;
}
