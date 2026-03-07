package LeThanhDo_2280600690.demo.service;

import LeThanhDo_2280600690.demo.model.CartItem;
import LeThanhDo_2280600690.demo.model.Product;
import LeThanhDo_2280600690.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing shopping cart.
 * Uses session scope to maintain cart state across user session.
 */
@Service
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
@RequiredArgsConstructor
public class CartService {
    private final ProductRepository productRepository;
    private final List<CartItem> cartItems = new ArrayList<>();

    /**
     * Lấy tất cả các item trong giỏ hàng
     * @return danh sách các item trong giỏ hàng
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    /**
     * Thêm sản phẩm vào giỏ hàng
     * @param productId ID của sản phẩm
     * @param quantity Số lượng cần thêm
     */
    public void addToCart(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại với ID: " + productId));

        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Nếu sản phẩm đã có trong giỏ, tăng số lượng
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // Nếu chưa có, thêm mới
            cartItems.add(new CartItem(product, quantity));
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     * @param productId ID của sản phẩm cần xóa
     */
    public void removeFromCart(Long productId) {
        cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Xóa sạch giỏ hàng
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * Tính tổng giá trị giỏ hàng
     * @return tổng giá trị
     */
    public double getTotalPrice() {
        return cartItems.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    /**
     * Tính tổng số lượng sản phẩm trong giỏ hàng
     * @return tổng số lượng
     */
    public int getTotalItems() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}

