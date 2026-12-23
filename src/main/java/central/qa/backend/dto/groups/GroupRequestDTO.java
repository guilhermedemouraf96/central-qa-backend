package central.qa.backend.dto.groups;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupRequestDTO(
    @NotBlank(message = "Insira um nome para um grupo válido")
    @Size(min = 5, max = 120, message = "O nome deve ter no mínimo 5 caracteres e no máximo 120 caracteres")
    String name,

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    String description
){
}
