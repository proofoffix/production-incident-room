package dev.toolstack.orders;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {

    /** The fix: load orders AND their items in one SQL query (a LEFT JOIN). */
    @EntityGraph(attributePaths = "items")
    @Query("select o from PurchaseOrder o")
    List<PurchaseOrder> findAllWithItems();
}
