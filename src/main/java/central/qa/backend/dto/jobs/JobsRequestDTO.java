package central.qa.backend.dto.jobs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobsRequestDTO(
@NotBlank(message = "Insira um nome válido")
    @Size(min = 3, max = 100, message = "O nome deve ter no mínimo 3 caracteres e no máximo 100 caracteres")
    String name,

    @NotBlank(message = "Insira uma descrição válida")
    @Size(min = 3, max = 255, message = "A descrição deve ter no mínimo 3 caracteres e no máximo 255 caracteres")
    String description


    ) {
    
}
