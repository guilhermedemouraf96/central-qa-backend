package central.qa.backend.dto.users;


public record CreateUsersRequestDTO(
        String name,
        String email,
        String password,
        Boolean isActive,
        Boolean isAdmin,
        Long jobId
        ) {
    
}
