package dev.toolstack.orders;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The fix: same code, but the repository fetches the items with the orders. */
@Service
public class FixedOrderSummary {
    private final OrderRepository orders;

    public FixedOrderSummary(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<String> listOrders() {
        return orders.findAllWithItems().stream()                              // 1 query, items included
            .map(o -> o.getCustomer() + ": " + o.getItems().size() + " items")
            .toList();
    }
}
