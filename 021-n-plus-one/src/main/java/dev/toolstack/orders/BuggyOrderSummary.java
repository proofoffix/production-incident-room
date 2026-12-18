package dev.toolstack.orders;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The incident: GET /orders. 1 query for the orders, then 1 more per order for its items. */
@Service
public class BuggyOrderSummary {
    private final OrderRepository orders;

    public BuggyOrderSummary(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<String> listOrders() {
        return orders.findAll().stream()                                       // query 1
            .map(o -> o.getCustomer() + ": " + o.getItems().size() + " items")  // BUG: +1 query for EACH order
            .toList();
    }
}
