package LeThanhDo_2280600690.demo.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Product product;
    private int quantity;

    /**
     * Tính tổng giá của item này
     * @return tổng giá (price * quantity)
     */
    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }
}

