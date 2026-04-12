package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetails;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/orders")
@Validated
public class OrdersController {

    private final OrderService orderService;
    private final EmployeeService employeeService;

    public OrdersController(OrderService orderService,
                            EmployeeService employeeService) {
        this.orderService = orderService;
        this.employeeService = employeeService;
    }

    @Loggable
    @GetMapping
    public String getOrders(@AuthenticationPrincipal CustomUserDetails user,
                            @RequestParam(required = false) String filter,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(defaultValue = "id,asc") String sort,
                            Model model) {

        if (filter == null) {
            filter = getDefaultFilter(user);
        }

        Long userId = user.getEmployeeId() == null ? user.getClientId() : user.getEmployeeId();

        Page<OrderDTO> ordersPage = orderService.getAllOrders(page, size, sort, userId, filter);
        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("ordersPage", ordersPage);
        model.addAttribute("employees", employeeService.getAllEmployee());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ordersPage.getTotalPages());
        model.addAttribute("size", size);
        model.addAttribute("sort", sort);
        model.addAttribute("currentEmployeeId", user.getEmployeeId());
        return "order/orders";
    }

    @Loggable
    @Secured({"ROLE_AD", "ROLE_EM"})
    @GetMapping("/{id}/approve")
    public String approveOrder(@AuthenticationPrincipal CustomUserDetails user,
                               @PathVariable Long id) {
        orderService.approveOrder(id, user.getEmployeeId());

        return "redirect:/orders";
    }

    @Loggable
    @Secured({"ROLE_AD", "ROLE_EM"})
    @GetMapping("/{id}/take")
    public String takeOrder(@AuthenticationPrincipal CustomUserDetails user,
                               @PathVariable Long id) {
        orderService.takeOrder(id, user.getEmployeeId());

        return "redirect:/orders";
    }

    @Loggable
    @Secured("ROLE_AD")
    @GetMapping("/{id}/assign")
    public String assignOrder(@RequestParam(required = true) Long employeeId,
                            @PathVariable Long id) {
        orderService.takeOrder(id, employeeId);

        return "redirect:/orders";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        orderService.cancelOrder(order);
        return "redirect:/orders";
    }

    @Loggable
    @GetMapping("/{id}")
    public String editOrder(
            @PathVariable Long id,
            @RequestParam(defaultValue = "view") String mode,
            Model model
    ) {
        OrderDTO order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("mode", mode);

        return "order/editOrder";
    }

    @Loggable
    @Secured("ROLE_CL")
    @PostMapping("/add/{applianceId}")
    public String addToCart(@PathVariable Long applianceId) {
        Long clientId = getCurrentClientId();
        orderService.addToCart(clientId, applianceId);

        return "redirect:/appliances";
    }

    @Loggable
    @Secured("ROLE_CL")
    @PostMapping("/{id}/buy")
    public String buyOrder(@PathVariable Long id) {
        orderService.buyOrder(id);

        return "redirect:/orders/" + id + "?mode=view";
    }

    @Loggable
    @PostMapping("/{id}/update")
    public String updateOrder(
            @PathVariable Long id,
            @RequestParam Map<String, String> params
    ) {
        OrderDTO order = orderService.getOrderById(id);

        for (OrderRowDTO row : order.getOrderRows()) {
            String key = "numbers[" + row.getId() + "]";

            if (params.containsKey(key)) {
                Long number = Long.parseLong(params.get(key));
                row.setNumber(number);

                orderService.updateOrderItem(row, id);
            }
        }

        return "redirect:/orders/" + id + "?mode=view";
    }

    @Loggable
    @GetMapping("/{orderId}/row/{rowId}/delete")
    public String deleteOrderRow(
            @PathVariable Long orderId,
            @PathVariable Long rowId
    ) {
        orderService.removeApplianceFromOrder(orderId, rowId);

        return "redirect:/orders/" + orderId + "?mode=edit";
    }

    @Loggable
    private Long getCurrentClientId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        return user.getClientId();
    }

    @Loggable
    private String getDefaultFilter(CustomUserDetails user) {
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_AD"))
                ? "all"
                : user.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ROLE_EM"))
                ? "my"
                : "my-cl";
    }

}
