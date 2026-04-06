package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface OrderService {

    void addApplianceToOrder(OrderDTO order, OrderRowDTO orderRow);
    void updateOrderItem (OrderRowDTO orderRow);
    void removeApplianceFromOrder(OrderDTO order, OrderRowDTO orderRow);
    OrderRowDTO getOrderRowById (Long id);

    void placeOrder(OrderDTO order);
    void updateOrder (OrderDTO order);
    void cancelOrder (OrderDTO order);
    OrderDTO getOrderById (Long id);
    List<OrderDTO> getOrdersByClientEmail(String email);
    List<OrderDTO> getAllByClient(ClientDTO client);
    List<OrderDTO> getPendingOrders();
    List<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId);
    List<OrderDTO> getAllByClientIdWithRows(Long clientId);
    List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId);
    void approveOrder(OrderDTO order);//, Employee employee);
    BigDecimal calculateOrderTotal(Set<OrderRowDTO> orderRows);

    List<OrderDTO> getAllOrders();
    boolean hasClientPendingOrders(ClientDTO client);
}
