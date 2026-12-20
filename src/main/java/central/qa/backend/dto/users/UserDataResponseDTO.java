package central.qa.backend.dto.users;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class UserDataResponseDTO {
    private Long id;
    private String name;
    private String email;
    private Boolean isActive;
    private Boolean isAdmin;
    private Long jobId;
    private String createdAt;
    private String updatedAt;
}
