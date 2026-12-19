package dev.toolstack.flashsale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * What a BuyController would call. Same fix as FixedFlashSale, production-style names.
 * The slow payment check runs OUTSIDE the database transaction (no connection held while waiting);
 * the transaction covers only the atomic decrement + saving the order, so both happen or neither does.
 * TransactionTemplate is used instead of a @Transactional helper method, so there is no self-invocation trap.
 */
@Service
public class FlashSaleService {
    private final ProductRepository products;
    private final TransactionTemplate tx;

    public FlashSaleService(ProductRepository products, TransactionTemplate tx) {
        this.products = products;
        this.tx = tx;
    }

    public boolean buy(long productId, int buyer) {
        FlashSaleRunner.paymentCheck();                             // slow step, outside the transaction
        Boolean confirmed = tx.execute(status -> {
            int updated = products.decrementStockIfAvailable(productId);
            if (updated == 0) {
                return false;                                       // 0 rows updated = sold out
            }
            products.saveOrder(productId, buyer);
            return true;
        });
        return Boolean.TRUE.equals(confirmed);
    }
}
