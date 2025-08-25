package org.example.shop;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private final Map<String, Integer> stock = Collections.synchronizedMap(new HashMap<>());
    private final Map<String, Integer> cart = Collections.synchronizedMap(new HashMap<>());

    public ShopController() {
        stock.put("SKU-BOOK", 5);
        stock.put("SKU-MOUSE", 2);
    }

    @PostMapping("/cart/add")
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam String sku, @RequestParam int qty) {
        if (qty <= 0) return ResponseEntity.badRequest().body(Map.of("error", "qty must be > 0"));

        int available = stock.getOrDefault(sku, 0);
        if (available < qty) {
            return ResponseEntity.badRequest().body(Map.of("error", "insufficient stock", "available", available));
        }
        cart.put(sku, cart.getOrDefault(sku, 0) + qty);
        stock.put(sku, available - qty);
        return ResponseEntity.ok(Map.of("sku", sku, "qty", cart.get(sku)));
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout() {
        if (cart.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "empty cart"));
        }
        int items = cart.values().stream().mapToInt(Integer::intValue).sum();
        cart.clear();
        return ResponseEntity.ok(Map.of("message", "order created", "items", items));
    }

    @GetMapping("/stock/{sku}")
    public ResponseEntity<Map<String, Object>> stock(@PathVariable String sku) {
        return ResponseEntity.ok(Map.of("sku", sku, "available", stock.getOrDefault(sku, 0)));
    }

    @DeleteMapping("/cart/clear")
    public ResponseEntity<Void> clearCart() {
        cart.clear();
        return ResponseEntity.noContent().build();
    }
}
