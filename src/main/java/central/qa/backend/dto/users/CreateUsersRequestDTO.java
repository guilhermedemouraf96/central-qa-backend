package central.qa.backend.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateUsersRequestDTO(
@NotBlank(message = "Insira um nome válido")
    @Size(min = 3, max = 100, message = "O nome deve ter no mínimo 3 caracteres e no máximo 100 caracteres")
    String name,

    @NotBlank(message = "Insira um email válido")
    @Pattern(
        regexp = "^[A-Za-z0-9+_.-]{5,}@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", 
        message = "Insira um formato de email válido"
    )
    String email,

    @NotBlank(message = "Insira uma senha válida")
    @Size(min = 8, max = 20, message = "A senha deve ter no mínimo 8 caracteres e no máximo 20 caracteres")
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\|,.<>\\/?~`]).{8,}$",
        message = "A senha deve conter pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial"
    )
    String password,

    @NotNull(message = "Insira um jobId válido")
    @Positive(message = "Insira um jobId válido")
    Long jobId
        ) {
    
}
