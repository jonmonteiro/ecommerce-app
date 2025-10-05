package ecommerce.controller;

import ecommerce.DTO.CartResponseDTO;
import ecommerce.DTO.CartRequestDTO;
import ecommerce.entities.User;
import ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/addToCart")
    public ResponseEntity<List<CartResponseDTO>> addToCart(@RequestBody CartRequestDTO request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.addToCart(request, user));
    }

    @GetMapping("/listUserProducts")
    public ResponseEntity<List<CartResponseDTO>> listUserProducts(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.listUserProducts(user));
    }

    @DeleteMapping("/removeFromCart/{productId}")
    public ResponseEntity<Void> removeFromCart(@PathVariable Long productId, @AuthenticationPrincipal User user) {
        cartService.removeFromCart(productId, user);
        return ResponseEntity.noContent().build();
    }   
}
