package ecommerce.service;

import ecommerce.DTO.PaymentDTO;
import ecommerce.entities.*;
import ecommerce.exceptions.PaymentException;
import ecommerce.repository.PaymentRepository;
import ecommerce.repository.PixRepository;
import ecommerce.repository.UserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.OptimisticLockingFailureException;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("0.01");
    private static final int MAX_RETRY_ATTEMPTS = 3;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PixRepository pixRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Transactional
    public Payment processPixPayment(PaymentDTO paymentDTO) {
        validatePixPaymentRequest(paymentDTO);

        User user = userRepository.findById(paymentDTO.getUserId())
                .orElseThrow(() -> new PaymentException("User not found"));

        List<CartProduct> cartItems = cartService.listUserCartProducts(user);
        if (cartItems.isEmpty()) {
            throw new PaymentException("Cart is empty");
        }

        BigDecimal totalAmount = calculateTotalAmount(cartItems);

        Pix pix = createPix(paymentDTO.getPixKey(), totalAmount);
        pixRepository.save(pix);

        Payment payment = new Payment(user, totalAmount, null);
        payment.setPix(pix);
        payment.setPaymentMethod(PaymentMethod.PIX);
        payment = paymentRepository.save(payment);

        try {
            processPix(pix);

            if (pix.getStatus() == PaymentStatus.CONFIRMED) {
                payment.setStatus(PaymentStatus.CONFIRMED);
                payment = paymentRepository.save(payment);
                
                Order order = new Order(user, payment, totalAmount);
                List<OrderItem> orderItems = cartItems.stream()
                    .map(cartProduct -> new OrderItem(
                        cartProduct.getProduct(),
                        cartProduct.getQuantity(),
                        BigDecimal.valueOf(cartProduct.getPrice())
                    ))
                    .toList();
                order.getOrderItems().addAll(orderItems);
                orderService.saveOrder(order);
                
                cartService.clearCart(user.getId());
                emailService.sendPaymentConfirmation(user.getLogin(), payment);
            }
        } catch (Exception e) {
            handlePaymentError(payment, pix, e);
            throw new PaymentException("Payment processing failed: " + e.getMessage());
        }

        return payment;
    }


    @Transactional
    public Payment processItemPixPayment(Long cartItemId, PaymentDTO paymentDTO) {
        validatePixPaymentRequest(paymentDTO);

        User user = userRepository.findById(paymentDTO.getUserId())
                .orElseThrow(() -> new PaymentException("User not found"));

        CartProduct cartItem = cartService.getCartItem(cartItemId, user)
                .orElseThrow(() -> new PaymentException("Cart item not found"));

        BigDecimal amount = BigDecimal.valueOf(cartItem.getPrice()).multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        Pix pix = createPix(paymentDTO.getPixKey(), amount);
        pixRepository.save(pix);

        Payment payment = new Payment(user, amount, null);
        payment.setPix(pix);
        payment.setPaymentMethod(PaymentMethod.PIX);
        payment = paymentRepository.save(payment);

        try {
            processPix(pix);

            if (pix.getStatus() == PaymentStatus.CONFIRMED) {
                payment.setStatus(PaymentStatus.CONFIRMED);
                payment = paymentRepository.save(payment);
                
                // Create order for single item
                Order order = new Order(user, payment, amount);
                OrderItem orderItem = new OrderItem(
                    cartItem.getProduct(),
                    cartItem.getQuantity(),
                    BigDecimal.valueOf(cartItem.getPrice())
                );
                order.getOrderItems().add(orderItem);
                orderService.saveOrder(order);
                
                cartService.removeFromCart(cartItemId, user);
                emailService.sendPaymentConfirmation(user.getLogin(), payment);
            }
        } catch (Exception e) {
            handlePaymentError(payment, pix, e);
            throw new PaymentException("Payment processing failed: " + e.getMessage());
        }

        return payment;
    }

    
    private BigDecimal calculateTotalAmount(List<CartProduct> cartItems) {
        return cartItems.stream()
                .map(item -> BigDecimal.valueOf(item.getPrice()).multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validatePixPaymentRequest(PaymentDTO paymentDTO) {
        if (paymentDTO.getUserId() == null || paymentDTO.getUserId().trim().isEmpty()) {
            throw new PaymentException("User ID is required");
        }
        if (paymentDTO.getPixKey() == null || paymentDTO.getPixKey().trim().isEmpty()) {
            throw new PaymentException("PIX key is required");
        }
    }

    private Pix createPix(String pixKey, BigDecimal amount) {
        if (amount.compareTo(MINIMUM_AMOUNT) < 0) {
            throw new PaymentException("Payment amount must be greater than " + MINIMUM_AMOUNT);
        }
        return new Pix(pixKey, amount);
    }

    private void processPix(Pix pix) {
        int attempts = 0;
        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                simulatePixProcessing(pix);
                break;
            } catch (OptimisticLockingFailureException e) {
                attempts++;
                if (attempts == MAX_RETRY_ATTEMPTS) {
                    throw new PaymentException("Failed to process PIX payment after " + MAX_RETRY_ATTEMPTS + " attempts");
                }
            }
        }
    }

    private void simulatePixProcessing(Pix pix) {
        try {
            Thread.sleep(2000);
            pix.setStatus(PaymentStatus.CONFIRMED);
            pix.setTransactionId(UUID.randomUUID().toString());
            pixRepository.save(pix);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PaymentException("PIX processing was interrupted");
        }
    }

    private void handlePaymentError(Payment payment, Pix pix, Exception e) {
        pix.setStatus(PaymentStatus.ERROR);
        pix.setErrorMessage(e.getMessage());
        pixRepository.save(pix);

        payment.setStatus(PaymentStatus.ERROR);
        paymentRepository.save(payment);
    }

    public Payment getPayment(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentException("Payment not found"));
    }

    @Transactional
    public Payment cancelPayment(Long id) {
        Payment payment = getPayment(id);
        
        if (payment.getStatus() == PaymentStatus.CONFIRMED) {
            throw new PaymentException("Cannot cancel a confirmed payment");
        }
        
        if (payment.getStatus() == PaymentStatus.CANCELLED) {
            throw new PaymentException("Payment is already cancelled");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        payment.getPix().setStatus(PaymentStatus.CANCELLED);
        return paymentRepository.save(payment);
    }
}

