package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.PermissionDenied;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @Loggable
    @Transactional
    @Override
    public void addApplianceToOrder(OrderDTO orderDto, OrderRowDTO rowDto) {

        Orders order = ordersRepository.findById(orderDto.getId())
                .orElseThrow(() -> new NotFoundException("order.notfound"));

        Appliance appliance = applianceRepository.findById(rowDto.getApplianceId())
                .orElseThrow(() -> new NotFoundException("appliance.notfound"));

        OrderRow row = new OrderRow();
        row.setOrder(order);
        row.setAppliance(appliance);
        row.setNumber(rowDto.getNumber());
        row.setAmount(rowDto.getAmount());

        order.getOrderRowSet().add(row);

        ordersRepository.save(order);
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

//        Orders order = ordersRepository.findById(orderId)
//                .orElseThrow(() -> new NotFoundException("order.notfound"));
//
//        order.getOrderRowSet().
//        ordersRepository.save(order);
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
    public void deleteAllOrderRow(Set<OrderRowDTO> rowDTOs, OrderDTO orderDto) {

        Orders order = ordersRepository.findById(orderDto.getId())
                .orElseThrow(() -> new NotFoundException("order.notfound"));

        Set<Long> idsToDelete = rowDTOs.stream()
                .map(OrderRowDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        order.getOrderRowSet().removeIf(row ->
                row.getId() != null && idsToDelete.contains(row.getId())
        );

        ordersRepository.save(order);
    }

    @Loggable
    @Override
    public OrderRowDTO getOrderRowById(Long id) {
        return orderRowMapper.toDto(applianceInOrderRepository.findById(id).orElseThrow(() -> new NotFoundException("orderitem.notfound")));
    }

    @Loggable
    @Transactional
    @Override
    public void placeOrder(OrderDTO order) {
        Employee employee = employeeRepository.findById(order.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("employee.notfound"));

        Client client = clientRepository.findById(order.getClientId())
                .orElseThrow(() -> new NotFoundException("client.notfound"));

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

    @Loggable
    @Transactional
    @Override
    public void updateOrder(OrderDTO dto) {
        Orders order = ordersRepository.findById(dto.getId())
                .orElseThrow(() -> new NotFoundException("order.notfound"));

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("employee.notfound"));

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new NotFoundException("client.notfound"));

        order.setEmployee(employee);
        order.setClient(client);
        order.setApproved(dto.getApproved());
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
    public List<OrderDTO> getOrdersByClientEmail(String email, int page, int size, String sort) {
        ClientDTO client = clientService.getClientByEmail(email);
        return getAllByClient(client, page, size, sort);
    }

    @Loggable
    @Override
    public List<OrderDTO> getAllByClient(ClientDTO client, int page, int size, String sort) {
        Client clientRep = clientRepository.findById(client.getId())
                .orElseThrow(() -> new NotFoundException("client.notfound"));

        return ordersRepository.findAllByClient(clientRep, buildPageable(page, size, sort)).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public List<OrderDTO> getPendingOrders(int page, int size, String sort) {
        return ordersRepository.findAllByApprovedFalse(buildPageable(page, size, sort)).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public List<OrderDTO> getAllByEmployeeIdAndApprovedFalse(Long employeeId, int page, int size, String sort) {
        return ordersRepository.finAllByEmployeeIdAndApprovedFalse(employeeId, buildPageable(page, size, sort)).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public List<OrderDTO> getAllByClientIdWithRows(Long clientId, int page, int size, String sort) {
        return ordersRepository.findAllByClientIdWithRows(clientId, buildPageable(page, size, sort)).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId, int page, int size, String sort) {
        return ordersRepository.finAllByClientIdAndApprovedFalse(clientId, buildPageable(page, size, sort)).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public List<OrderDTO> getAllByClientIdApprovedFalse(Long clientId) {
        return ordersRepository.finAllByClientIdAndApprovedFalse(clientId).stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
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
    public BigDecimal calculateOrderTotal(Set<OrderRowDTO> orderRows) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderRowDTO orderRow : orderRows){
            sum = sum.add(orderRow.getAmount());
        }
        return sum;
    }

    @Loggable
    @Override
    public Page<OrderDTO> getAllOrders(int page, int size, String sort, Long userId, String filter) {
        return switch (filter) {
            case "my" -> ordersRepository.findAllByEmployee(
                    employeeRepository.findById(userId).orElseThrow(() -> new NotFoundException("employee.notfound")),
                    buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
            case "not-approved" -> ordersRepository.findAllByApprovedFalse(buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
            case "unassigned" -> ordersRepository.findByEmployeeIsNull(buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
            case "my-unapproved" -> ordersRepository.finAllByEmployeeIdAndApprovedFalse(userId, buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
            case "my-cl" -> ordersRepository.findAllByClient(
                            clientRepository.findById(userId).orElseThrow(() -> new NotFoundException("client.notfound")),
                            buildPageable(page, size, sort))
                    .map(orderMapper::toDto);

            default -> ordersRepository.findAll(buildPageable(page, size, sort))
                    .map(orderMapper::toDto);
        };
    }

    @Loggable
    @Override
    public boolean hasClientPendingOrders(ClientDTO client) {
        return !getAllByClientIdApprovedFalse(client.getId()).isEmpty();
    }

    private OrderRow mapRow(OrderRowDTO dto, Orders order) {
        Appliance appliance = applianceRepository.findById(dto.getApplianceId())
                .orElseThrow(() -> new NotFoundException("appliance.notfound"));

        OrderRow row = new OrderRow();
        row.setOrder(order);
        row.setAppliance(appliance);
        row.setNumber(dto.getNumber());

        row.setAmount(
                appliance.getPrice().multiply(BigDecimal.valueOf(dto.getNumber()))
        );

        return row;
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
