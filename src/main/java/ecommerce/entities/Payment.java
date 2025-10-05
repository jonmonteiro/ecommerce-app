package ecommerce.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private BigDecimal amount;
    
    private LocalDateTime createdAt;
    
    @OneToOne
    @JoinColumn(name = "pix_id")
    private Pix pix;

    @OneToOne
    @JoinColumn(name = "card_id")
    private CardPayment creditCard;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    public Payment(User user, BigDecimal amount, Pix pix, CardPayment creditCard) {
        this.user = user;
        this.amount = amount;
        this.pix = pix;
        this.creditCard = creditCard;
        this.createdAt = LocalDateTime.now();
        this.paymentMethod = pix != null ? PaymentMethod.PIX : 
                          creditCard != null ? PaymentMethod.CREDIT_CARD : 
                          PaymentMethod.CASH;
        this.status = PaymentStatus.PENDING;
    }

    public Payment(User user, BigDecimal amount, Object unused) {
        this(user, amount, null, null);
    }
}
