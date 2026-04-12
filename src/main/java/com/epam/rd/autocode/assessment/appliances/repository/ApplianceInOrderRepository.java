package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplianceInOrderRepository extends JpaRepository<OrderRow, Long> {
     Optional<OrderRow> findByOrderIdAndApplianceId(Long orderId, Long applianceId);
}
