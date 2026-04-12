package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import org.springframework.data.domain.Page;

public interface OrderService {
    void updateOrderItem (OrderRowDTO orderRow, Long orderId);
    void removeApplianceFromOrder(Long orderId, Long orderRowId);
    void cancelOrder (OrderDTO order);
    OrderDTO getOrderById (Long id);
    Page<OrderDTO> getAllByClient(Long clientId, int page, int size, String sort);
    Page<OrderDTO> getAllByEmployee(Long employeeId, int page, int size, String sort);
    Page<OrderDTO> getPendingOrders(int page, int size, String sort);
    Page<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId, int page, int size, String sort);
    Page<OrderDTO> getAllByEmployeeIsNull(int page, int size, String sort);
    void approveOrder(Long orderId, Long employeeId);
    Page<OrderDTO> getAllOrders(int page, int size, String sort, Long userId, String filter);
    void addToCart(Long clientId, Long applianceId);
    void buyOrder(Long id);
    void takeOrder(Long orderId, Long employeeId);
}
