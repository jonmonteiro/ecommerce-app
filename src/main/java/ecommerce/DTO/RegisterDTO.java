package ecommerce.DTO;

import ecommerce.entities.UserRole;
import jakarta.validation.constraints.NotEmpty;

public record RegisterDTO(
    Long id,
    String login, 
    @NotEmpty
    String password, 
    @NotEmpty
    UserRole role) {
}
