package ecommerce.DTO;

import jakarta.validation.constraints.NotEmpty;

public record ProductDTO(
    Long id,
    @NotEmpty
    String name,
    @NotEmpty
    Double price,
    @NotEmpty
    Integer quantity) {
   
}
