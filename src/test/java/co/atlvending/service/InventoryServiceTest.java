package co.atlvending.service;

import co.atlvending.api.dto.RestockRequest;
import co.atlvending.config.VendingConfig;
import co.atlvending.messaging.SaleEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain unit tests for slot stock. No Quarkus boot, so no Docker/Podman needed:
 * {@code ./mvnw test -Dtest=InventoryServiceTest}
 */
class InventoryServiceTest {

    private final InventoryService inventory = new InventoryService();

    @BeforeEach
    void configure() {
        inventory.config = new VendingConfig() {
            public int maxRestockQuantity() {
                return 100;
            }

            public String currency() {
                return "USD";
            }

            public int restockThreshold() {
                return 5;
            }
        };
    }

    private static SaleEvent sale() {
        return new SaleEvent(1L, "COKE-12", 250, Instant.now());
    }

    @Test
    void restockingAnUnsoldSlotAddsToItsStartingStock() {
        // A slot starts with 8, so after adding 5 and selling one there are 12.
        inventory.restock(1L, new RestockRequest("COKE-12", 5));

        assertTrue(inventory.decrementAndCheck(sale()).isEmpty(), "no restock alert at 12 units");
    }

    @Test
    void restockedUnitsCanAllBeSold() {
        inventory.restock(1L, new RestockRequest("COKE-12", 5));

        // 8 + 5 = 13 units; the eighth sale is the first to reach the threshold of 5.
        for (int i = 0; i < 7; i++) {
            assertTrue(inventory.decrementAndCheck(sale()).isEmpty());
        }
        assertEquals(5, inventory.decrementAndCheck(sale()).orElseThrow().remaining());
    }

    @Test
    void restockingASoldSlotAddsToWhatIsLeft() {
        inventory.setStock(1L, "COKE-12", 2);
        inventory.restock(1L, new RestockRequest("COKE-12", 3));

        assertEquals(4, inventory.decrementAndCheck(sale()).orElseThrow().remaining());
    }
}
