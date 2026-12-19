package dev.toolstack.flashsale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** What a BuyController would call. Same fix as FixedFlashSale, production-style names. */
@Service
public class FlashSaleService {
    private final ProductRepository products;

    public FlashSaleService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    public boolean buy(long productId, int buyer) {
        FlashSaleRunner.paymentCheck();                             // same slow step, no longer dangerous
        int updated = products.decrementStockIfAvailable(productId);
        if (updated == 0) {
            return false;                                           // 0 rows updated = sold out
        }
        products.saveOrder(productId, buyer);
        return true;
    }
}
