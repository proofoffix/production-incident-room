package dev.toolstack.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "orders")
public class PurchaseOrder {
    @Id
    private Long id;
    private String customer;

    @OneToMany(mappedBy = "order")              // LAZY by default: items load only when you touch them
    private List<OrderItem> items;

    public String getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
