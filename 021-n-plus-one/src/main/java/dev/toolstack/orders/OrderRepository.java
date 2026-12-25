package dev.toolstack.orders;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {

    /** The fix, query 2: load the items of all these orders at once. Hibernate fills order.getItems() on each one. */
    @Query("select o from PurchaseOrder o left join fetch o.items where o in :orders")
    List<PurchaseOrder> loadItems(@Param("orders") List<PurchaseOrder> orders);
}
