package LeThanhDo_2280600690.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerName;
    private String phone;
    private String email;
    
    @Column(length = 1000)
    private String shippingAddress;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderDetail> orderDetails = new ArrayList<>();
    
    /**
     * Tính tổng giá trị đơn hàng
     * @return tổng giá trị
     */
    public double getTotalPrice() {
        if (orderDetails == null || orderDetails.isEmpty()) {
            return 0;
        }
        return orderDetails.stream()
                .mapToDouble(OrderDetail::getTotalPrice)
                .sum();
    }
    
    /**
     * Tính tổng số lượng sản phẩm trong đơn hàng
     * @return tổng số lượng
     */
    public int getTotalItems() {
        if (orderDetails == null || orderDetails.isEmpty()) {
            return 0;
        }
        return orderDetails.stream()
                .mapToInt(OrderDetail::getQuantity)
                .sum();
    }
}

