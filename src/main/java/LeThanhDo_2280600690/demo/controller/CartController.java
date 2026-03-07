package LeThanhDo_2280600690.demo.controller;

import LeThanhDo_2280600690.demo.service.CartService;
import LeThanhDo_2280600690.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;

    /**
     * Hiển thị giỏ hàng
     * @param model Model để truyền dữ liệu vào view
     * @return view cart.html
     */
    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        model.addAttribute("totalItems", cartService.getTotalItems());
        return "cart";
    }

    /**
     * Thêm sản phẩm vào giỏ hàng
     * @param productId ID của sản phẩm
     * @param quantity Số lượng (mặc định là 1)
     * @return redirect về trang sản phẩm hoặc giỏ hàng
     */
    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable("productId") Long productId,
                            @RequestParam(value = "quantity", defaultValue = "1") int quantity) {
        cartService.addToCart(productId, quantity);
        return "redirect:/products";
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     * @param productId ID của sản phẩm cần xóa
     * @return redirect về trang giỏ hàng
     */
    @GetMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable("productId") Long productId) {
        cartService.removeFromCart(productId);
        return "redirect:/cart";
    }

    /**
     * Xóa sạch giỏ hàng
     * @return redirect về trang giỏ hàng
     */
    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    /**
     * Hiển thị form checkout
     * @param model Model để truyền dữ liệu vào view
     * @return view checkout.html
     */
    @GetMapping("/checkout")
    public String showCheckoutForm(Model model) {
        if (cartService.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        model.addAttribute("totalItems", cartService.getTotalItems());
        return "checkout";
    }

    /**
     * Xử lý checkout - tạo đơn hàng từ giỏ hàng
     * @param customerName Tên khách hàng
     * @param phone Số điện thoại
     * @param email Email
     * @param shippingAddress Địa chỉ giao hàng
     * @param model Model để truyền dữ liệu vào view
     * @return redirect đến trang chi tiết đơn hàng
     */
    @PostMapping("/checkout")
    public String checkout(@RequestParam("customerName") String customerName,
                          @RequestParam("phone") String phone,
                          @RequestParam("email") String email,
                          @RequestParam("shippingAddress") String shippingAddress,
                          Model model) {
        if (cartService.getCartItems().isEmpty()) {
            model.addAttribute("error", "Giỏ hàng trống");
            return "redirect:/cart";
        }

        if (customerName == null || customerName.trim().isEmpty()) {
            model.addAttribute("error", "Vui lòng nhập tên khách hàng");
            model.addAttribute("cartItems", cartService.getCartItems());
            model.addAttribute("totalPrice", cartService.getTotalPrice());
            model.addAttribute("totalItems", cartService.getTotalItems());
            return "checkout";
        }

        try {
            // Tạo đơn hàng từ giỏ hàng
            var order = orderService.createOrderFromCart(
                customerName.trim(), 
                phone != null ? phone.trim() : "",
                email != null ? email.trim() : "",
                shippingAddress != null ? shippingAddress.trim() : "",
                cartService.getCartItems()
            );
            
            // Xóa sạch giỏ hàng sau khi tạo đơn hàng thành công
            cartService.clearCart();
            
            return "redirect:/orders/detail/" + order.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cartItems", cartService.getCartItems());
            model.addAttribute("totalPrice", cartService.getTotalPrice());
            model.addAttribute("totalItems", cartService.getTotalItems());
            return "checkout";
        }
    }
}

