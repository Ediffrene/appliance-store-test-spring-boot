package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {

    List<Orders> findAllByClient(Client client);
    List<Orders> findAllByApprovedFalse();

    @Query("SELECT DISTINCT o FROM Orders o " +
            "LEFT JOIN FETCH o.orderRowSet rows " +
            "LEFT JOIN FETCH rows.appliance app " +
            "WHERE o.client.id = :clientId")
    List<Orders> findAllByClientIdWithRows(@Param("clientId") Long clientId);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "WHERE o.employee.id = :employeeId " +
            "AND approved = false")
    List<Orders> finAllByEmployeeIdAndApprovedFalse(@Param("employeeId") Long employeeId);

    @Query("SELECT DISTINCT o FROM Orders o " +
            "WHERE o.client.id = :clientId " +
            "AND approved = false")
    List<Orders> finAllByClientIdAndApprovedFalse(@Param("clientId") Long clientId);

}
