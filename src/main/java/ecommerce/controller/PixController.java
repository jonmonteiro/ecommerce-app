package ecommerce.controller;

import ecommerce.DTO.PaymentDTO;
import ecommerce.DTO.PaymentResponseDTO;
import ecommerce.entities.Payment;
import ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PixController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/pix")
    public ResponseEntity<PaymentResponseDTO> processCartPixPayment(@RequestBody PaymentDTO paymentDTO) {
        Payment payment = paymentService.processPixPayment(paymentDTO);
        return ResponseEntity.ok(new PaymentResponseDTO(payment));
    }

    @PostMapping("/pix/{cartItemId}")
    public ResponseEntity<PaymentResponseDTO> processCartItemPixPayment(@PathVariable Long cartItemId, @RequestBody PaymentDTO paymentDTO) {
        Payment payment = paymentService.processItemPixPayment(cartItemId, paymentDTO);
        return ResponseEntity.ok(new PaymentResponseDTO(payment));
    }

    @GetMapping("/getPayment/{id}")
    public ResponseEntity<PaymentResponseDTO> getPayment(@PathVariable Long id) {
        Payment payment = paymentService.getPayment(id);
        return ResponseEntity.ok(new PaymentResponseDTO(payment));
    }

    @PatchMapping("/cancel/{id}")
    public ResponseEntity<PaymentResponseDTO> cancelPayment(@PathVariable Long id) {
        Payment payment = paymentService.cancelPayment(id);
        return ResponseEntity.ok(new PaymentResponseDTO(payment));
    }
}
