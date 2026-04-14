package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.exception.NotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.PermissionDenied;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private ApplianceInOrderRepository applianceInOrderRepository;
    @Mock private OrdersRepository ordersRepository;
    @Mock private ApplianceRepository applianceRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl service;

    private Orders order;
    private OrderRow row;
    private Appliance appliance;
    private Client client;
    private Employee employee;
    private OrderDTO orderDTO;

    @BeforeEach
    void init() {
        client = Client.builder().id(1L).build();
        employee = Employee.builder().id(10L).build();

        appliance = Appliance.builder()
                .id(100L)
                .price(BigDecimal.valueOf(200))
                .build();

        row = OrderRow.builder()
                .id(50L)
                .appliance(appliance)
                .number(2L)
                .amount(BigDecimal.valueOf(400))
                .build();

        order = Orders.builder()
                .id(200L)
                .client(client)
                .employee(employee)
                .orderRowSet(new HashSet<>(Set.of(row)))
                .approved(false)
                .paid(false)
                .build();

        row.setOrder(order);

        orderDTO = new OrderDTO();
        orderDTO.setId(200L);
    }

    @Test
    void updateOrderItem_updatesFields() {
        OrderRowDTO dto = new OrderRowDTO();
        dto.setId(50L);
        dto.setApplianceId(100L);
        dto.setNumber(5L);
        dto.setAmount(BigDecimal.valueOf(1000));

        when(applianceInOrderRepository.findById(50L)).thenReturn(Optional.of(row));
        when(applianceRepository.findById(100L)).thenReturn(Optional.of(appliance));

        service.updateOrderItem(dto, 200L);

        assertThat(row.getNumber()).isEqualTo(5);
        assertThat(row.getAmount()).isEqualByComparingTo("1000");
    }

    @Test
    void updateOrderItem_whenRowNotFound_shouldThrow() {
        when(applianceInOrderRepository.findById(999L)).thenReturn(Optional.empty());

        OrderRowDTO dto = new OrderRowDTO();
        dto.setId(999L);

        assertThatThrownBy(() -> service.updateOrderItem(dto, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeApplianceFromOrder_removesRow() {
        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));

        service.removeApplianceFromOrder(200L, 50L);

        assertThat(order.getOrderRowSet()).isEmpty();
        verify(ordersRepository).save(order);
    }

    @Test
    void removeApplianceFromOrder_whenOrderMissing_shouldThrow() {
        when(ordersRepository.findById(200L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.removeApplianceFromOrder(200L, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancelOrder_deletesOrder() {
        OrderDTO dto = new OrderDTO();
        dto.setId(200L);

        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));

        service.cancelOrder(dto);

        assertThat(order.getOrderRowSet()).isEmpty();
        verify(ordersRepository).delete(order);
    }

    @Test
    void approveOrder_setsApprovedTrue() {
        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));

        service.approveOrder(200L, 10L);

        assertThat(order.getApproved()).isTrue();
    }

    @Test
    void approveOrder_whenDifferentEmployee_shouldThrow() {
        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.approveOrder(200L, 999L))
                .isInstanceOf(PermissionDenied.class);
    }

    @Test
    void addToCart_incrementsExistingRow() {
        row.setNumber(1L);

        when(ordersRepository.findByClientIdAndPaidFalse(1L))
                .thenReturn(Optional.of(order));
        when(applianceInOrderRepository.findByOrderIdAndApplianceId(200L, 100L))
                .thenReturn(Optional.of(row));

        service.addToCart(1L, 100L);

        assertThat(row.getNumber()).isEqualTo(2);
        verify(ordersRepository).save(order);
    }

    @Test
    void addToCart_addsNewRow() {
        order.setOrderRowSet(new HashSet<>());

        when(ordersRepository.findByClientIdAndPaidFalse(1L))
                .thenReturn(Optional.of(order));
        when(applianceInOrderRepository.findByOrderIdAndApplianceId(200L, 100L))
                .thenReturn(Optional.empty());
        when(applianceRepository.findById(100L)).thenReturn(Optional.of(appliance));

        service.addToCart(1L, 100L);

        assertThat(order.getOrderRowSet()).hasSize(1);
        verify(ordersRepository).save(order);
    }

    @Test
    void buyOrder_marksAsPaid() {
        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));

        service.buyOrder(200L);

        assertThat(order.getPaid()).isTrue();
        verify(ordersRepository).save(order);
    }

    @Test
    void takeOrder_assignsEmployee() {
        order.setEmployee(null);

        when(ordersRepository.findById(200L)).thenReturn(Optional.of(order));
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        service.takeOrder(200L, 10L);

        assertThat(order.getEmployee()).isEqualTo(employee);
    }

    @Test
    void getPendingOrders_buildsPageableCorrectly() {
        when(ordersRepository.findAllByApprovedFalse(any())).thenReturn(Page.empty());

        service.getPendingOrders(1, 5, "id,desc");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(ordersRepository).findAllByApprovedFalse(captor.capture());

        Pageable pageable = captor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("id").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getAllByClient_returnsMappedPage() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ordersRepository.findAllByClient(eq(client), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result = service.getAllByClient(1L, 0, 10, "id,asc");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllByClient_throwsWhenClientNotFound() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAllByClient(1L, 0, 10, "id,asc"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("client.notfound");
    }

    @Test
    void getAllByEmployee_returnsMappedPage() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(ordersRepository.findAllByEmployee(eq(employee), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result = service.getAllByEmployee(10L, 0, 10, "id,asc");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllByEmployee_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAllByEmployee(10L, 0, 10, "id,asc"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("employee.notfound");
    }

    @Test
    void getAllByEmployeeIdAndApprovedFalse_returnsMappedPage() {
        when(ordersRepository.finAllByEmployeeIdAndApprovedFalse(eq(10L), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllByEmployeeIdAndApprovedFalse(10L, 0, 10, "id,asc");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllByEmployeeIsNull_returnsMappedPage() {
        when(ordersRepository.findByEmployeeIsNull(any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllByEmployeeIsNull(0, 10, "id,asc");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_default_mapsToDto() {
        when(ordersRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 1L, "unknown");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void addToCart_throwsWhenClientNotFound() {
        when(ordersRepository.findByClientIdAndPaidFalse(1L))
                .thenReturn(Optional.empty());
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addToCart(1L, 100L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void pageable_ascExplicit() {
        when(ordersRepository.findAllByApprovedFalse(any())).thenReturn(Page.empty());

        service.getPendingOrders(0, 10, "id,asc");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(ordersRepository).findAllByApprovedFalse(captor.capture());

        assertThat(captor.getValue().getSort().getOrderFor("id").getDirection())
                .isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void getAllOrders_my_filter() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(ordersRepository.findAllByEmployee(eq(employee), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 10L, "my");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_notApproved_filter() {
        when(ordersRepository.findAllByApprovedFalse(any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 10L, "not-approved");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_unassigned_filter() {
        when(ordersRepository.findByEmployeeIsNull(any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 10L, "unassigned");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_myUnapproved_filter() {
        when(ordersRepository.finAllByEmployeeIdAndApprovedFalse(eq(10L), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 10L, "my-unapproved");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_myClient_filter() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ordersRepository.findAllByClient(eq(client), any()))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 1L, "my-cl");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void getAllOrders_default_filter() {
        when(ordersRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        Page<OrderDTO> result =
                service.getAllOrders(0, 10, "id,asc", 1L, "something-else");

        assertThat(result.getContent()).containsExactly(orderDTO);
    }

    @Test
    void addToCart_createsNewOrder_flow() {
        when(ordersRepository.findByClientIdAndPaidFalse(1L))
                .thenReturn(Optional.empty());

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        Orders savedOrder = Orders.builder()
                .id(999L)
                .client(client)
                .orderRowSet(new HashSet<>())
                .build();

        when(ordersRepository.save(any(Orders.class)))
                .thenReturn(savedOrder);

        when(applianceInOrderRepository.findByOrderIdAndApplianceId(999L, 100L))
                .thenReturn(Optional.empty());

        when(applianceRepository.findById(100L))
                .thenReturn(Optional.of(appliance));

        service.addToCart(1L, 100L);

        verify(ordersRepository, atLeastOnce()).save(any(Orders.class));
    }

    @Test
    void getOrderById_returnsDto_whenOrderExists() {
        when(ordersRepository.findByIdWithRows(200L))
                .thenReturn(Optional.of(order));

        when(orderMapper.toDto(order)).thenReturn(orderDTO);

        OrderDTO result = service.getOrderById(200L);

        assertThat(result).isSameAs(orderDTO);

        verify(ordersRepository).findByIdWithRows(200L);
        verify(orderMapper).toDto(order);
    }

    @Test
    void getOrderById_throwsException_whenOrderNotFound() {
        when(ordersRepository.findByIdWithRows(200L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getOrderById(200L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("order.notfound");

        verify(ordersRepository).findByIdWithRows(200L);
        verifyNoInteractions(orderMapper);
    }
}