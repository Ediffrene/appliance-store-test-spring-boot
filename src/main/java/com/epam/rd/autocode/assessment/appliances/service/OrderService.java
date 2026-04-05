package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface OrderService {

    void addApplianceToOrder(Orders order, OrderRow orderRow);
    void updateOrderItem (OrderRow orderRow);
    void removeApplianceFromOrder(Orders order, OrderRow orderRow);
    OrderRow getOrderRowById (Long id);

    void placeOrder(Orders order);
    void updateOrder (Orders order);
    void cancelOrder (Orders order);
    Orders getOrderById (Long id);
    List<Orders> getOrdersByClientEmail(String email);
    List<Orders> getAllByClient(Client client);
    List<Orders> getPendingOrders();
    List<Orders> getAllByEmployeeIdAndApprovedFalse(Long employeeId);
    List<Orders> findAllByClientIdWithRows(Long clientId);
    List<Orders> getAllByClientIdApprovedFalse(Long clientId);
    void approveOrder(Orders order);//, Employee employee);
    BigDecimal calculateOrderTotal(Set<OrderRow> orderRows);

    List<Orders> getAllOrders();
    boolean hasClientPendingOrders(Client client);
}
