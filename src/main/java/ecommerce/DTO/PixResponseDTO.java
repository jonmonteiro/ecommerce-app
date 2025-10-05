package ecommerce.DTO;

import ecommerce.entities.PaymentStatus;
import ecommerce.entities.Pix;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PixResponseDTO {
    private Long id;
    private String pixKey;
    private Double amount;
    private LocalDateTime createdAt;
    private PaymentStatus status;
    private String transactionId;
    private String errorMessage;

    public PixResponseDTO(Pix pix) {
        this.id = pix.getId();
        this.pixKey = pix.getPixKey();
        this.amount = pix.getAmount().doubleValue();
        this.createdAt = pix.getCreatedAt();
        this.status = pix.getStatus();
        this.transactionId = pix.getTransactionId();
        this.errorMessage = pix.getErrorMessage();
    }

}
