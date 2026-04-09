package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDTO;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/orders")
@Validated
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    public OrdersController(OrderService orderService,
                            ClientService clientService,
                            EmployeeService employeeService,
                            ApplianceService applianceService) {
        this.orderService = orderService;
        this.clientService = clientService;
        this.employeeService = employeeService;
        this.applianceService = applianceService;
    }

    @Loggable
    @GetMapping
    public String getOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/orders";
    }

    @Loggable
    @GetMapping("/add")
    public String addOrderPage(Model model) {
        model.addAttribute("order", new OrderDTO());
        model.addAttribute("clients", clientService.getAllClient());
        model.addAttribute("employees", employeeService.getAllEmployee());
        return "order/newOrder";
    }

    @Loggable
    @PostMapping("/add-order")
    public String addOrder(OrderDTO order) {
        orderService.placeOrder(order);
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
    @GetMapping("/{id}/edit")
    public String editOrder(@PathVariable Long id, Model model) {
        OrderDTO order = orderService.getOrderById(id);

        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRows());

        return "order/editOrder";
    }

    @Loggable
    @GetMapping("/{id}/choice-appliance")
    public String chooseAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.getAllAppliance());
        return "order/choiceAppliance";
    }

    @Loggable
    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@RequestParam Long ordersId,
                               @RequestParam Long applianceId,
                               @RequestParam Long numbers,
                               @RequestParam Double price) {

        OrderDTO order = orderService.getOrderById(ordersId);
        ApplianceDTO appliance = applianceService.getApplianceById(applianceId);

        OrderRowDTO row = new OrderRowDTO();
        row.setApplianceId(appliance.getId());
        row.setApplianceName(appliance.getName());
        row.setNumber(numbers);
        row.setAmount(BigDecimal.valueOf(price * numbers));

        orderService.addApplianceToOrder(order, row);

        return "redirect:/orders/" + ordersId + "/edit";
    }

    @Loggable
    @Secured({"ROLE_AD", "ROLE_EM"})
    @GetMapping("/{id}/approved")
    public String approveOrder(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        orderService.approveOrder(order);
        return "redirect:/orders";
    }

    @Loggable
    @GetMapping("/{id}/unapproved")
    public String unapproveOrder(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        order.setApproved(false);
        orderService.updateOrder(order);
        return "redirect:/orders";
    }

}
