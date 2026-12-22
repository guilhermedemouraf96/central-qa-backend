package central.qa.backend.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordRequestDTO(
    @NotBlank(message = "Insira a senha atual")
    String oldPassword,

    @NotBlank(message = "Insira uma senha válida")
    @Size(min = 8, max = 20, message = "A senha deve ter no mínimo 8 caracteres e no máximo 20 caracteres")
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\|,.<>\\/?~`]).{8,}$",
        message = "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial"
    )
    String newPassword
){}
