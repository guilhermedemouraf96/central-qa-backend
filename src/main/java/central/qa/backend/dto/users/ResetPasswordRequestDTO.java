package central.qa.backend.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ResetPasswordRequestDTO(
        @NotBlank(message = "Insira um email válido")
        @Pattern(
                regexp = "^[A-Za-z0-9+_.-]{5,}@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Insira um formato de email válido")
        String email) {
}
