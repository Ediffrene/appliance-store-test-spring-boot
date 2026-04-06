package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final OrdersRepository ordersRepository;
    private final ClientService clientService;
    private final ApplianceRepository applianceRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final OrderRowMapper orderRowMapper;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(ApplianceInOrderRepository applianceInOrderRepository, OrdersRepository ordersRepository, ClientService clientService, ApplianceRepository applianceRepository, EmployeeRepository employeeRepository, ClientRepository clientRepository, OrderRowMapper orderRowMapper, OrderMapper orderMapper) {
        this.applianceInOrderRepository = applianceInOrderRepository;
        this.ordersRepository = ordersRepository;
        this.clientService = clientService;
        this.applianceRepository = applianceRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.orderRowMapper = orderRowMapper;
        this.orderMapper = orderMapper;
    }

    @Transactional
    @Override
    public void addApplianceToOrder(OrderDTO orderDto, OrderRowDTO rowDto) {

        Orders order = ordersRepository.findById(orderDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Appliance appliance = applianceRepository.findById(rowDto.getApplianceId())
                .orElseThrow(() -> new EntityNotFoundException("Appliance not found"));

        OrderRow row = new OrderRow();
        row.setOrder(order);
        row.setAppliance(appliance);
        row.setNumber(rowDto.getNumber());
        row.setAmount(rowDto.getAmount());

        order.getOrderRowSet().add(row);

        ordersRepository.save(order);
    }

    @Transactional
    @Override
    public void updateOrderItem(OrderRowDTO orderRow) {
        OrderRow existing = applianceInOrderRepository.findById(orderRow.getId())
                .orElseThrow(() -> new EntityNotFoundException("Order item not found"));

        Appliance appliance = applianceRepository.findById(orderRow.getApplianceId())
                .orElseThrow();

        existing.setAppliance(appliance);
        existing.setNumber(orderRow.getNumber());
        existing.setAmount(orderRow.getAmount());

        applianceInOrderRepository.save(existing);
    }

    @Transactional
    @Override
    public void removeApplianceFromOrder(OrderDTO order, OrderRowDTO orderRow) {
        if (orderRow.getId() == null) {
            throw new EntityNotFoundException("Order item not found");
        }
        if (!applianceInOrderRepository.existsById(orderRow.getId())) {
            throw new EntityNotFoundException("Order item with id " + orderRow.getId() + " not found");
        }

        order.getOrderRows().remove(orderRow);
        updateOrder(order);
    }

    @Transactional
    public void deleteAllOrderRow(Set<OrderRowDTO> rowDTOs, OrderDTO orderDto) {

        Orders order = ordersRepository.findById(orderDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Set<Long> idsToDelete = rowDTOs.stream()
                .map(OrderRowDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        order.getOrderRowSet().removeIf(row ->
                row.getId() != null && idsToDelete.contains(row.getId())
        );

        ordersRepository.save(order);
    }

    @Override
    public OrderRowDTO getOrderRowById(Long id) {
        return orderRowMapper.toDto(applianceInOrderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order item not found")));
    }

    @Transactional
    @Override
    public void placeOrder(OrderDTO order) {
        Employee employee = employeeRepository.findById(order.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Client client = clientRepository.findById(order.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Orders newOrder = new Orders();
        newOrder.setEmployee(employee);
        newOrder.setClient(client);
        newOrder.setApproved(false);

        Set<OrderRow> rows = order.getOrderRows().stream()
                .map(rowDto -> mapRow(rowDto, newOrder))
                .collect(Collectors.toSet());

        newOrder.setOrderRowSet(rows);

        ordersRepository.save(newOrder);
    }

    @Transactional
    @Override
    public void updateOrder(OrderDTO dto) {
        Orders order = ordersRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        order.setEmployee(employee);
        order.setClient(client);
        order.setApproved(dto.getApproved());
    }

    @Transactional
    @Override
    public void cancelOrder(OrderDTO order) {
        if (order.getId() == null) {
            throw new EntityNotFoundException("Order not found");
        }
        if (!ordersRepository.existsById(order.getId())) {
            throw new EntityNotFoundException("Order with id " + order.getId() + " not found");
        }

        deleteAllOrderRow(order.getOrderRows(), order);
        ordersRepository.deleteById(order.getId());
    }

    @Override
    public OrderDTO getOrderById(Long id) {
        return orderMapper.toDto(ordersRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order not found")));
    }

    @Override
    public List<OrderDTO> getOrdersByClientEmail(String email) {
        ClientDTO client = clientService.getClientByEmail(email);
        return getAllByClient(client);
    }

    @Override
    public List<OrderDTO> getAllByClient(ClientDTO client) {
        Client clientRep = clientRepository.findById(client.getId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        return ordersRepository.findAllByClient(clientRep).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getPendingOrders() {
        return ordersRepository.findAllByApprovedFalse().stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId) {
        return ordersRepository.finAllByEmployeeIdAndApprovedFalse(employeeId).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getAllByClientIdWithRows(Long clientId) {
        return ordersRepository.findAllByClientIdWithRows(clientId).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId) {
        return ordersRepository.finAllByClientIdAndApprovedFalse(clientId).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void approveOrder(OrderDTO order){//, Employee employee) {
//        if(!order.getEmployee().equals(employee)){
//            throw new PermissionDenied("The order does not apply to the employee");
//        }
        order.setApproved(true);
        updateOrder(order);
    }

    @Override
    public BigDecimal calculateOrderTotal(Set<OrderRowDTO> orderRows) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderRowDTO orderRow : orderRows){
            sum = sum.add(orderRow.getAmount());
        }
        return sum;
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return ordersRepository.findAll().stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasClientPendingOrders(ClientDTO client) {
        return !getAllByClientIdApprovedFalse(client.getId()).isEmpty();
    }

    private OrderRow mapRow(OrderRowDTO dto, Orders order) {
        Appliance appliance = applianceRepository.findById(dto.getApplianceId())
                .orElseThrow(() -> new RuntimeException("Appliance not found"));

        OrderRow row = new OrderRow();
        row.setOrder(order);
        row.setAppliance(appliance);
        row.setNumber(dto.getNumber());

        row.setAmount(
                appliance.getPrice().multiply(BigDecimal.valueOf(dto.getNumber()))
        );

        return row;
    }

}
