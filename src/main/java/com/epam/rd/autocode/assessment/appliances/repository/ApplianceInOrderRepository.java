package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplianceInOrderRepository extends JpaRepository<OrderRow, Long> {

     @Query("SELECT o FROM OrderRow o " +
             "JOIN FETCH o.appliance " +
             "WHERE o.order.id = :orderId")
     Page<OrderRow> findAllByOrderId(@Param("orderId") Long orderId, Pageable page);

     Optional<OrderRow> findByOrderIdAndApplianceId(Long orderId, Long applianceId);

}
