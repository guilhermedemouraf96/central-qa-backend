package central.qa.backend.dto.groups;

import java.util.UUID;

public record GroupResponseDTO(
    
    UUID id,
    String name,
    String description,
    boolean isActive,
    String createdAt
){
}
