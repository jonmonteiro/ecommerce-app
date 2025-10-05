package ecommerce.DTO;

import ecommerce.entities.Payment;
import ecommerce.entities.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {
    private Long id;
    private String userEmail;
    private Double amount;
    private LocalDateTime createdAt;
    private PixResponseDTO pix;
    private PaymentStatus status;

    public PaymentResponseDTO(Payment payment) {
        this.id = payment.getId();
        this.userEmail = payment.getUser().getLogin();
        this.amount = payment.getAmount().doubleValue();
        this.createdAt = payment.getCreatedAt();
        this.status = payment.getStatus();
        if (payment.getPix() != null) {
            this.pix = new PixResponseDTO(payment.getPix());
        }
    }

}
