package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    List<Appliance> findAllByModel(String model);
    List<Appliance> findAllByCategory(Category category);
    List<Appliance> findAllByPowerType(PowerType powerType);
    List<Appliance> findAllByManufacturer(Manufacturer manufacturer);
    List<Appliance> findByNameContainingIgnoreCase(String partOfName);

}
