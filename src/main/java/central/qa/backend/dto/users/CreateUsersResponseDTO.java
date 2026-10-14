package central.qa.backend.dto.users;

import java.time.LocalDateTime;

public record CreateUsersResponseDTO(
    Long id, 
    String name, 
    String email, 
    Boolean isActive, 
    Boolean isAdmin, 
    Long jobId, 
    LocalDateTime createdAt
    ) {

}
