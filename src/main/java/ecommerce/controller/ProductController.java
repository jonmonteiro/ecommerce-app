package ecommerce.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ecommerce.DTO.ProductDTO;
import ecommerce.entities.Product;


@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Autowired
    private ProductService saleService;

    @PostMapping("/createProduct")
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO productDTO) throws JsonProcessingException {
        Product savedProduct = saleService.createProduct(productDTO);
        return ResponseEntity.ok(savedProduct);
    }

    @DeleteMapping("/deleteProduct/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) throws JsonProcessingException {
        saleService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/updateProduct/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) throws JsonProcessingException {
        Product updatedProduct = saleService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    @GetMapping("/ListAllProducts")
    public ResponseEntity<Page<Product>> getAllProducts(@RequestParam int page, @RequestParam int itens) {
        return ResponseEntity.ok(saleService.getAllProducts(page, itens));
    }

    @GetMapping("/getProduct/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.getProduct(id));
    }
}