package central.qa.backend.dto.users;

public record TokenResponseDTO(String accessToken, String tokenType, long expiresIn, boolean admin) {
}
