package ecommerce.DTO;

import java.util.List;

public record CartRequestDTO(
    List<CartItemRequestDTO> items
) {}
