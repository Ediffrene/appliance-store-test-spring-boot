package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.PermissionDenied;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {

    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final OrdersRepository ordersRepository;
    private final ClientService clientService;

    public OrderServiceImpl(ApplianceInOrderRepository applianceInOrderRepository, OrdersRepository ordersRepository, ClientService clientService) {
        this.applianceInOrderRepository = applianceInOrderRepository;
        this.ordersRepository = ordersRepository;
        this.clientService = clientService;
    }

    @Transactional
    @Override
    public void addApplianceToOrder(Orders order, OrderRow orderRow) {
        order.getOrderRowSet().add(orderRow);
        updateOrder(order);
        addApplianceToOrder(orderRow);
    }

    public void addApplianceToOrder(OrderRow orderRow) {
        applianceInOrderRepository.save(orderRow);
    }

    @Transactional
    @Override
    public void updateOrderItem(OrderRow orderRow) {
        if (orderRow.getId() == null) {
            throw new EntityNotFoundException("Order item not found");
        }
        if (!applianceInOrderRepository.existsById(orderRow.getId())) {
            throw new EntityNotFoundException("Order item with id " + orderRow.getId() + " not found");
        }
        applianceInOrderRepository.save(orderRow);
    }

    @Transactional
    @Override
    public void removeApplianceFromOrder(Orders order, OrderRow orderRow) {
        if (orderRow.getId() == null) {
            throw new EntityNotFoundException("Order item not found");
        }
        if (!applianceInOrderRepository.existsById(orderRow.getId())) {
            throw new EntityNotFoundException("Order item with id " + orderRow.getId() + " not found");
        }

        order.getOrderRowSet().remove(orderRow);
        updateOrder(order);
    }

    public void deleteAllOrderRow(Set<OrderRow> orderRows) {
        applianceInOrderRepository.deleteAll(orderRows);
    }

    @Override
    public OrderRow getOrderRowById(Long id) {
        return applianceInOrderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order item not found"));
    }

    @Transactional
    @Override
    public void placeOrder(Orders order) {
        for (OrderRow orderRow: order.getOrderRowSet()){
            addApplianceToOrder(orderRow);
        }
        ordersRepository.save(order);
    }

    @Transactional
    @Override
    public void updateOrder(Orders order) {
        if (order.getId() == null) {
            throw new EntityNotFoundException("Order not found");
        }
        if (!ordersRepository.existsById(order.getId())) {
            throw new EntityNotFoundException("Order with id " + order.getId() + " not found");
        }

        ordersRepository.save(order);
    }

    @Transactional
    @Override
    public void cancelOrder(Orders order) {
        if (order.getId() == null) {
            throw new EntityNotFoundException("Order not found");
        }
        if (!ordersRepository.existsById(order.getId())) {
            throw new EntityNotFoundException("Order with id " + order.getId() + " not found");
        }

        deleteAllOrderRow(order.getOrderRowSet());
        ordersRepository.delete(order);
    }

    @Override
    public Orders getOrderById(Long id) {
        return ordersRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order not found"));
    }

    @Override
    public List<Orders> getOrdersByClientEmail(String email) {
        Client client = clientService.getClientByEmail(email);
        return getAllByClient(client);
    }

    @Override
    public List<Orders> getAllByClient(Client client) {
        return ordersRepository.findAllByClient(client);
    }

    @Override
    public List<Orders> getPendingOrders() {
        return ordersRepository.findAllByApprovedFalse();
    }

    @Override
    public List<Orders> getAllByEmployeeIdAndApprovedFalse(Long employeeId) {
        return ordersRepository.finAllByEmployeeIdAndApprovedFalse(employeeId);
    }

    @Override
    public List<Orders> findAllByClientIdWithRows(Long clientId) {
        return ordersRepository.findAllByClientIdWithRows(clientId);
    }

    @Override
    public List<Orders> getAllByClientIdApprovedFalse(Long clientId) {
        return ordersRepository.finAllByClientIdAndApprovedFalse(clientId);
    }

    @Transactional
    @Override
    public void approveOrder(Orders order){//, Employee employee) {
//        if(!order.getEmployee().equals(employee)){
//            throw new PermissionDenied("The order does not apply to the employee");
//        }
        order.setApproved(true);
        updateOrder(order);
    }

    @Override
    public BigDecimal calculateOrderTotal(Set<OrderRow> orderRows) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderRow orderRow : orderRows){
            sum = sum.add(orderRow.getAmount());
        }
        return sum;
    }

    @Override
    public List<Orders> getAllOrders() {
        return ordersRepository.findAll();
    }

    @Override
    public boolean hasClientPendingOrders(Client client) {
        return !getAllByClientIdApprovedFalse(client.getId()).isEmpty();
    }


}
