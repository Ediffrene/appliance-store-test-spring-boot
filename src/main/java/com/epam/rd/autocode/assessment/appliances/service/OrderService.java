package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface OrderService {

    void addApplianceToOrder(OrderDTO order, OrderRowDTO orderRow);
    void updateOrderItem (OrderRowDTO orderRow, Long orderId);
    void removeApplianceFromOrder(Long orderId, Long orderRowId);
    OrderRowDTO getOrderRowById (Long id);

    void placeOrder(OrderDTO order);
    void updateOrder (OrderDTO order);
    void cancelOrder (OrderDTO order);
    OrderDTO getOrderById (Long id);
    List<OrderDTO> getOrdersByClientEmail(String email, int page, int size, String sort);
    List<OrderDTO> getAllByClient(ClientDTO client, int page, int size, String sort);
    List<OrderDTO> getPendingOrders(int page, int size, String sort);
    List<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId, int page, int size, String sort);
    List<OrderDTO> getAllByClientIdWithRows(Long clientId, int page, int size, String sort);
    List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId, int page, int size, String sort);
    List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId);
    void approveOrder(Long orderId, Long employeeId);
    BigDecimal calculateOrderTotal(Set<OrderRowDTO> orderRows);

    Page<OrderDTO> getAllOrders(int page, int size, String sort, Long userId, String filter);
    boolean hasClientPendingOrders(ClientDTO client);
    void addToCart(Long clientId, Long applianceId);

    void buyOrder(Long id);
    void takeOrder(Long orderId, Long employeeId);
}
