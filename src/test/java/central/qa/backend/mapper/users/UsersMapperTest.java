package central.qa.backend.mapper.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.entity.users.Users;

class UsersMapperTest {
    private final UsersMapper usersMapper = new UsersMapper();

    @Test
    void listResponseContainsStatusOnceAndUsersInData() throws Exception {
        LocalDateTime createdAt = LocalDateTime.parse("2026-10-14T20:05:18.921689");
        List<UserDataResponseDTO> users = List.of(
                usersMapper.toUserDataDTO(Users.builder()
                        .id(7L)
                        .name("Guilherme")
                        .email("guilherme@example.com")
                        .isActive(true)
                        .isAdmin(false)
                        .jobId(1L)
                        .createdAt(createdAt)
                        .updatedAt(createdAt)
                        .build()),
                usersMapper.toUserDataDTO(Users.builder()
                        .id(8L)
                        .name("Melissa Dev")
                        .email("melissa@example.com")
                        .isActive(true)
                        .isAdmin(false)
                        .jobId(1L)
                        .createdAt(createdAt)
                        .updatedAt(createdAt)
                        .build()));
        DataApiResponseDTO<List<UserDataResponseDTO>> response = usersMapper.toApiResponseDTO(users);

        assertTrue(response.getResponse().isStatus());
        assertNull(response.getResponse().getId());
        assertEquals(2, response.getData().size());
        assertEquals(7L, response.getData().get(0).getId());
    }
}
