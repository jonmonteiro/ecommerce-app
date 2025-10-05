package ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ecommerce.DTO.StripeRequest;
import ecommerce.DTO.StripeResponse;
import ecommerce.entities.User;
import ecommerce.service.StripeService;

@RestController
@RequestMapping("/api/card")
public class CheckoutController {

    @Autowired
    private StripeService stripeService;

    @PostMapping("/checkout")
    public ResponseEntity<StripeResponse> checkoutCart(
            @RequestBody StripeRequest stripeRequest,
            @AuthenticationPrincipal User user) {
        StripeResponse stripeResponse = stripeService.checkoutProducts(stripeRequest);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stripeResponse);
    }

    @PostMapping("/checkout/{cartItemId}")
    public ResponseEntity<StripeResponse> checkoutCartItem(
            @PathVariable Long cartItemId,
            @RequestBody StripeRequest stripeRequest,
            @AuthenticationPrincipal User user) {
        StripeResponse stripeResponse = stripeService.checkoutProducts(stripeRequest);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(stripeResponse);
    }
}
