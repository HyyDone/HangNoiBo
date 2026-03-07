package LeThanhDo_2280600690.demo.controller;

import LeThanhDo_2280600690.demo.model.Order;
import LeThanhDo_2280600690.demo.service.OrderService;
import LeThanhDo_2280600690.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ProductRepository productRepository;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("order", new Order());
        model.addAttribute("products", productRepository.findAll());
        return "orders/add";
    }

    @PostMapping("/add")
    public String addOrder(@Valid @ModelAttribute("order") Order order,
                          BindingResult result,
                          @RequestParam(value = "productIds", required = false) List<Long> productIds,
                          @RequestParam(value = "quantities", required = false) List<Integer> quantities,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("products", productRepository.findAll());
            return "orders/add";
        }

        // Nếu có sản phẩm được chọn, tạo OrderDetails
        if (productIds != null && quantities != null && !productIds.isEmpty()) {
            try {
                Order savedOrder = orderService.createOrder(order, productIds, quantities);
                return "redirect:/orders/detail/" + savedOrder.getId();
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", e.getMessage());
                model.addAttribute("products", productRepository.findAll());
                return "orders/add";
            }
        } else {
            // Nếu không có sản phẩm, chỉ lưu Order
            orderService.createOrder(order, new ArrayList<>(), new ArrayList<>());
            return "redirect:/orders";
        }
    }

    @GetMapping("/edit/{id}")
    public String showUpdateForm(@PathVariable("id") Long id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("products", productRepository.findAll());
        return "orders/edit";
    }

    @PostMapping("/update/{id}")
    public String updateOrder(@PathVariable("id") Long id,
                             @Valid @ModelAttribute("order") Order order,
                             BindingResult result,
                             @RequestParam(value = "productIds", required = false) List<Long> productIds,
                             @RequestParam(value = "quantities", required = false) List<Integer> quantities,
                             Model model) {
        if (result.hasErrors()) {
            order.setId(id);
            model.addAttribute("products", productRepository.findAll());
            return "orders/edit";
        }

        // Xóa OrderDetails cũ và tạo mới
        Order existingOrder = orderService.getOrderById(id);
        existingOrder.setCustomerName(order.getCustomerName());
        
        if (productIds != null && quantities != null && !productIds.isEmpty()) {
            // Xóa OrderDetails cũ
            existingOrder.getOrderDetails().clear();
            orderService.createOrder(existingOrder, productIds, quantities);
        }
        
        return "redirect:/orders/detail/" + id;
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable("id") Long id) {
        try {
            orderService.deleteOrder(id);
        } catch (IllegalArgumentException e) {
            // Handle error if needed
        }
        return "redirect:/orders";
    }

    @GetMapping("/detail/{id}")
    public String orderDetail(@PathVariable("id") Long id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        return "orders/detail";
    }
}

