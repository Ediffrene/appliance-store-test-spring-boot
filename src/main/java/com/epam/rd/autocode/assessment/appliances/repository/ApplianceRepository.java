package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    Page<Appliance> findAllByModel(String model, Pageable page);
    Page<Appliance> findAllByCategory(Category category, Pageable page);
    Page<Appliance> findAllByPowerType(PowerType powerType, Pageable page);
    Page<Appliance> findAllByManufacturer(Manufacturer manufacturer, Pageable page);
    List<Appliance> findAllByManufacturer(Manufacturer manufacturer);
    Page<Appliance> findByNameContainingIgnoreCase(String partOfName, Pageable page);

}
