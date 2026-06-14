package org.example.inventoryservice.controller;

import org.example.inventoryservice.entity.Product;
import org.example.inventoryservice.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProduct(@PathVariable Long productId) {
        Product product = productService.getById(productId);
        return ResponseEntity.ok(product);
    }

    @PutMapping("/{productId}/reduce")
    public ResponseEntity<String> reduceQuantity(@PathVariable Long productId, @RequestParam int quantity) {
        productService.reduceQuantity(productId, quantity);
        return ResponseEntity.ok("Stok uğurla azaldıldı.");
    }
}


@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleRuntimeException(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
