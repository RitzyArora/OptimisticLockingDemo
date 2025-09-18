package com.example.LockingDemo.Controller;

import com.example.LockingDemo.Entity.Product;
import com.example.LockingDemo.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    @Autowired
    public ProductController(ProductService service) {
        this.service = service;
    }

    // GET product by id
    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    // Update quantity directly
    @PutMapping("/{id}")
    public ResponseEntity<Product> setQuantity(@PathVariable Long id, @RequestParam int quantity) {
        return ResponseEntity.ok(service.updateQuantity(id, quantity));
    }

    // Increase with retry logic
    @PostMapping("/{id}/increase")
    public ResponseEntity<String> increase(@PathVariable Long id, @RequestParam int delta) {
        try {
            service.increaseQuantityWithRetry(id, delta, 1);
            return ResponseEntity.ok("OK");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Optimistic lock failed: " + e.getMessage());
        }
    }

}

