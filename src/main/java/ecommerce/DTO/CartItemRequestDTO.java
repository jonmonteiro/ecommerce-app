package ecommerce.DTO;

public record CartItemRequestDTO(
    Long productId,
    Integer quantity
) {}
