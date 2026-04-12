package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.PermissionDenied;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {

    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final OrdersRepository ordersRepository;
    private final ApplianceRepository applianceRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(ApplianceInOrderRepository applianceInOrderRepository, OrdersRepository ordersRepository, ApplianceRepository applianceRepository, EmployeeRepository employeeRepository, ClientRepository clientRepository, OrderMapper orderMapper) {
        this.applianceInOrderRepository = applianceInOrderRepository;
        this.ordersRepository = ordersRepository;
        this.applianceRepository = applianceRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.orderMapper = orderMapper;
    }

    @Loggable
    @Transactional
    @Override
    public void updateOrderItem(OrderRowDTO orderRow, Long orderId) {
        OrderRow existing = applianceInOrderRepository.findById(orderRow.getId())
                .orElseThrow(() -> new NotFoundException("orderitem.notfound"));

        Appliance appliance = applianceRepository.findById(orderRow.getApplianceId())
                .orElseThrow();

        existing.setAppliance(appliance);
        existing.setNumber(orderRow.getNumber());
        existing.setAmount(orderRow.getAmount());
    }

    @Loggable
    @Transactional
    @Override
    public void removeApplianceFromOrder(Long orderId, Long orderRowId) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("order.notfound"));

        order.getOrderRowSet().removeIf(row ->
                row.getId() != null && row.getId().equals(orderRowId)
        );

        ordersRepository.save(order);
    }

    @Loggable
    @Transactional
    @Override
    public void cancelOrder(OrderDTO orderDTO) {
        Orders order = ordersRepository.findById(orderDTO.getId())
                .orElseThrow(() -> new NotFoundException("order.notfound"));

        order.getOrderRowSet().clear();

        ordersRepository.delete(order);
    }

    @Loggable
    @Override
    public OrderDTO getOrderById(Long id) {
        return orderMapper.toDto(ordersRepository.findByIdWithRows(id).orElseThrow(() -> new NotFoundException("order.notfound")));
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllByClient(Long clientId, int page, int size, String sort) {
        return ordersRepository.findAllByClient(
                        clientRepository.findById(clientId).orElseThrow(() -> new NotFoundException("client.notfound")),
                        buildPageable(page, size, sort))
                .map(orderMapper::toDto);
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllByEmployee(Long employeeId, int page, int size, String sort) {
        return ordersRepository.findAllByEmployee(
                        employeeRepository.findById(employeeId).orElseThrow(() -> new NotFoundException("employee.notfound")),
                        buildPageable(page, size, sort))
                .map(orderMapper::toDto);
    }

    @Loggable
    @Override
    public Page<OrderDTO> getPendingOrders(int page, int size, String sort) {
        return ordersRepository.findAllByApprovedFalse(buildPageable(page, size, sort))
                .map(orderMapper::toDto);
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId, int page, int size, String sort) {
        return ordersRepository.finAllByEmployeeIdAndApprovedFalse(employeeId, buildPageable(page, size, sort))
                .map(orderMapper::toDto);
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllByEmployeeIsNull(int page, int size, String sort) {
        return ordersRepository.findByEmployeeIsNull(buildPageable(page, size, sort))
                .map(orderMapper::toDto);
    }

    @Loggable
    @Transactional
    @Override
    public void approveOrder(Long orderId, Long employeeId) {
        Orders order = ordersRepository.findById(orderId).orElseThrow(() -> new NotFoundException("order.notfound"));
        if(order.getEmployee()!=null && !order.getEmployee().getId().equals(employeeId)){
            throw new PermissionDenied("access.denied");
        }
        order.setApproved(true);
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllOrders(int page, int size, String sort, Long userId, String filter) {
        return switch (filter) {
            case "my" -> getAllByEmployee(userId, page, size, sort);
            case "not-approved" -> getPendingOrders(page, size, sort);
            case "unassigned" -> getAllByEmployeeIsNull(page, size, sort);
            case "my-unapproved" -> getAllByEmployeeIdAndApprovedFalse(userId, page, size, sort);
            case "my-cl" -> getAllByClient(userId, page, size, sort);

            default -> ordersRepository.findAll(buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
        };
    }

    @Loggable
    @Transactional
    @Override
    public void addToCart(Long clientId, Long applianceId) {

        Orders order = ordersRepository
                .findByClientIdAndPaidFalse(clientId)
                .orElseGet(() -> createNewOrder(clientId));

        Optional<OrderRow> existingRow =
                applianceInOrderRepository.findByOrderIdAndApplianceId(order.getId(), applianceId);

        if (existingRow.isPresent()) {
            OrderRow row = existingRow.get();
            row.setNumber(row.getNumber() + 1);

        } else {
            Appliance appliance = applianceRepository.findById(applianceId)
                    .orElseThrow();

            OrderRow newRow = OrderRow.builder()
                    .order(order)
                    .appliance(appliance)
                    .number(1L)
                    .amount(appliance.getPrice())
                    .build();

            order.getOrderRowSet().add(newRow);
        }

        ordersRepository.save(order);
    }

    @Loggable
    @Transactional
    @Override
    public void buyOrder(Long id) {
        Orders order = ordersRepository.findById(id).orElseThrow(() -> new NotFoundException("order.notfound"));
        order.setPaid(true);
        ordersRepository.save(order);
    }

    @Loggable
    @Transactional
    @Override
    public void takeOrder(Long orderId, Long employeeId) {
        Orders order = ordersRepository.findById(orderId).orElseThrow(() -> new NotFoundException("order.notfound"));
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new NotFoundException("employee.notfound"));
        order.setEmployee(employee);
    }

    private Orders createNewOrder(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow();

        Orders order = Orders.builder()
                .client(client)
                .approved(false)
                .paid(false)
                .orderRowSet(new HashSet<>())
                .build();

        return ordersRepository.save(order);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "asc";

        Sort.Direction dir = direction.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(page, size, Sort.by(dir, field));
    }

}
