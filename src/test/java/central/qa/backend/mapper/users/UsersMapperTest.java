package central.qa.backend.mapper.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.entity.jobs.Jobs;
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
                        .jobId(Jobs.builder().id(1L).build())
                        .createdAt(createdAt)
                        .updatedAt(createdAt)
                        .build()),
                usersMapper.toUserDataDTO(Users.builder()
                        .id(8L)
                        .name("Melissa Dev")
                        .email("melissa@example.com")
                        .isActive(true)
                        .isAdmin(false)
                        .jobId(Jobs.builder().id(1L).build())
                        .createdAt(createdAt)
                        .updatedAt(createdAt)
                        .build()));
        DataApiResponseDTO<List<UserDataResponseDTO>> response = usersMapper.toApiResponseDTO(users);

        assertTrue(response.getResponse().isStatus());
        assertNull(response.getResponse().getId());
        assertEquals(2, response.getData().size());
        assertEquals(7L, response.getData().get(0).getId());
    }

    @Test
    void toEntityMapsRequestAsAnActiveNonAdminUser() {
        UserRequestDTO request = new UserRequestDTO(
                "Example User", "example@example.com", "Secret123!", 4L);

        Jobs job = Jobs.builder().id(request.jobId()).build();
        Users user = usersMapper.toEntity(request, job);

        assertEquals(request.name(), user.getName());
        assertEquals(request.email(), user.getEmail());
        assertEquals(request.password(), user.getPassword());
        assertTrue(user.getIsActive());
        assertFalse(user.getIsAdmin());
        assertEquals(job, user.getJobId());
        assertNotNull(user.getCreatedAt());
        assertNull(user.getUpdatedAt());
    }

    @Test
    void toEntityReturnsNullForNullRequest() {
        assertNull(usersMapper.toEntity(null, null));
    }

    @Test
    void toResponseDtoReturnsNullForNullUser() {
        assertNull(usersMapper.toResponseDTO(null));
    }

    @Test
    void toResponseDtoIncludesSuccessStatusAndUserId() {
        ResponseWrapperDTO response = usersMapper.toResponseDTO(Users.builder().id(12L).build());

        assertTrue(response.getResponse().isStatus());
        assertEquals(12L, response.getResponse().getId());
    }

    @Test
    void userResponseMapsTimestampsAndWrapsData() {
        LocalDateTime createdAt = LocalDateTime.parse("2026-10-14T20:05:18.921689");
        Users user = Users.builder()
                .id(15L)
                .name("Example User")
                .email("example@example.com")
                .isActive(true)
                .isAdmin(false)
                .jobId(Jobs.builder().id(4L).build())
                .createdAt(createdAt)
                .updatedAt(null)
                .build();

        DataApiResponseDTO<UserDataResponseDTO> response = usersMapper.toUserResponseDTO(user);

        assertTrue(response.getResponse().isStatus());
        assertEquals(15L, response.getData().getId());
        assertEquals(createdAt.toString(), response.getData().getCreatedAt());
        assertNull(response.getData().getUpdatedAt());
    }
}
