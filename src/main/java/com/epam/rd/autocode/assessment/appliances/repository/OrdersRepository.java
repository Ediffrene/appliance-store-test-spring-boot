package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {

    Page<Orders> findAllByClient(Client client, Pageable page);
    Page<Orders> findAllByEmployee(Employee employee, Pageable page);
    Page<Orders> findAllByApprovedFalse(Pageable page);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "LEFT JOIN FETCH o.orderRowSet rows " +
            "LEFT JOIN FETCH rows.appliance app " +
            "WHERE o.client.id = :clientId")
    Page<Orders> findAllByClientIdWithRows(@Param("clientId") Long clientId, Pageable page);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "WHERE o.employee.id = :employeeId " +
            "AND approved = false")
    Page<Orders> finAllByEmployeeIdAndApprovedFalse(@Param("employeeId") Long employeeId, Pageable page);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "WHERE o.client.id = :clientId " +
            "AND approved = false")
    Page<Orders> finAllByClientIdAndApprovedFalse(@Param("clientId") Long clientId, Pageable page);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "WHERE o.client.id = :clientId " +
            "AND approved = false")
    List<Orders> finAllByClientIdAndApprovedFalse(@Param("clientId") Long clientId);

    Optional<Orders> findByClientIdAndPaidFalse(Long clientId);

    @EntityGraph(attributePaths = {"orderRowSet", "orderRowSet.appliance"})
    @Query("SELECT o FROM Orders o WHERE o.id = :orderId")
    Optional<Orders> findByIdWithRows(@Param("orderId") Long orderId);

    Page<Orders> findByEmployeeIsNull(Pageable pageable);
}
