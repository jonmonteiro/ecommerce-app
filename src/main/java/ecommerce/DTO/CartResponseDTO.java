package ecommerce.DTO;

import ecommerce.entities.CartProduct;

public record CartResponseDTO(
    Long id,
    Long productId,
    String userId,
    String productName,
    Double price,
    Integer quantity,
    Double total
) {
        public static CartResponseDTO fromEntity(CartProduct product) {
        return new CartResponseDTO(
            product.getId(),
            product.getProduct().getId(),
            product.getUser().getId(),
            product.getName(),
            product.getPrice(),
            product.getQuantity(),
            product.getPrice() * product.getQuantity()
        );
    }
}
