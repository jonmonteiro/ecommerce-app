package ecommerce.DTO;

import jakarta.validation.constraints.NotEmpty;

public record AuthenticationDTO(
    String login, 
    @NotEmpty
    String password) {
}
