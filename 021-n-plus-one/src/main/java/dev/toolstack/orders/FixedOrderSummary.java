package dev.toolstack.orders;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The fix: 1 query for the orders, then 1 query for ALL their items. */
@Service
public class FixedOrderSummary {
    private final OrderRepository orders;

    public FixedOrderSummary(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<String> listOrders() {
        List<PurchaseOrder> page = orders.findAll();                           // query 1: the orders
        orders.loadItems(page);                                                // query 2: items for all of them
        return page.stream()
            .map(o -> o.getCustomer() + ": " + o.getItems().size() + " items")
            .toList();
    }
}
