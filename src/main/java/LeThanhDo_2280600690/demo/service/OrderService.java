package LeThanhDo_2280600690.demo.service;

import LeThanhDo_2280600690.demo.model.CartItem;
import LeThanhDo_2280600690.demo.model.Order;
import LeThanhDo_2280600690.demo.model.OrderDetail;
import LeThanhDo_2280600690.demo.model.Product;
import LeThanhDo_2280600690.demo.repository.OrderRepository;
import LeThanhDo_2280600690.demo.repository.OrderDetailRepository;
import LeThanhDo_2280600690.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing orders.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;

    /**
     * Tạo đơn hàng với danh sách sản phẩm
     * @param order Đơn hàng
     * @param productIds Danh sách ID sản phẩm
     * @param quantities Danh sách số lượng tương ứng
     * @return Đơn hàng đã được lưu
     */
    public Order createOrder(Order order, List<Long> productIds, List<Integer> quantities) {
        if (productIds == null || quantities == null || productIds.size() != quantities.size()) {
            throw new IllegalArgumentException("Danh sách sản phẩm và số lượng không hợp lệ");
        }

        // Lưu Order trước
        Order savedOrder = orderRepository.save(order);

        // Tạo OrderDetails
        List<OrderDetail> orderDetails = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            Integer quantity = quantities.get(i);

            if (quantity > 0) {
                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại với ID: " + productId));

                OrderDetail detail = new OrderDetail();
                detail.setOrder(savedOrder);
                detail.setProduct(product);
                detail.setQuantity(quantity);
                orderDetails.add(detail);
            }
        }

        // Lưu OrderDetails
        if (!orderDetails.isEmpty()) {
            orderDetailRepository.saveAll(orderDetails);
            savedOrder.setOrderDetails(orderDetails);
        }

        return savedOrder;
    }

    /**
     * Tạo đơn hàng từ giỏ hàng
     * @param customerName Tên khách hàng
     * @param phone Số điện thoại
     * @param email Email
     * @param shippingAddress Địa chỉ giao hàng
     * @param cartItems Danh sách CartItem từ giỏ hàng
     * @return Đơn hàng đã được lưu
     */
    public Order createOrderFromCart(String customerName, String phone, String email, String shippingAddress, List<CartItem> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống");
        }

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setPhone(phone != null ? phone.trim() : "");
        order.setEmail(email != null ? email.trim() : "");
        order.setShippingAddress(shippingAddress != null ? shippingAddress.trim() : "");

        // Lưu Order trước
        Order savedOrder = orderRepository.save(order);

        // Chuyển CartItems thành OrderDetails
        List<OrderDetail> orderDetails = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(cartItem.getProduct());
            detail.setQuantity(cartItem.getQuantity());
            orderDetails.add(detail);
        }

        // Lưu OrderDetails
        orderDetailRepository.saveAll(orderDetails);
        savedOrder.setOrderDetails(orderDetails);

        return savedOrder;
    }

    /**
     * Lấy tất cả đơn hàng
     * @return Danh sách đơn hàng
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Lấy đơn hàng theo ID
     * @param id ID đơn hàng
     * @return Đơn hàng
     */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Đơn hàng không tồn tại với ID: " + id));
    }

    /**
     * Xóa đơn hàng (sẽ tự động xóa OrderDetails nhờ Cascade)
     * @param id ID đơn hàng
     */
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new IllegalArgumentException("Đơn hàng không tồn tại với ID: " + id);
        }
        orderRepository.deleteById(id);
    }
}

