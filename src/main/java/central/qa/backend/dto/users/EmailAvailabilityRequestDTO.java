package central.qa.backend.dto.users;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailAvailabilityRequestDTO(
        @NotBlank @Email String email) {
}
