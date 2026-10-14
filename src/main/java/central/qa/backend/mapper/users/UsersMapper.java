package central.qa.backend.mapper.users;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.CreateUsersResponseDTO;
import central.qa.backend.entity.users.Users;

@Component 
public class UsersMapper {


    public Users toEntity(CreateUsersRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        Users users = new Users();
        users.setName(dto.name());
        users.setEmail(dto.email());
        users.setPassword(dto.password());
        users.setIsActive(true);
        users.setIsAdmin(dto.isAdmin());
        users.setJobId(dto.jobId());
        users.setCreatedAt(now);
        users.setUpdatedAt(now);
        return users;
    }

    public CreateUsersResponseDTO toDTO(Users users) {
        if (users == null) {
            return null;
        }

        return new CreateUsersResponseDTO(
                users.getId(),
                users.getName(),
                users.getEmail(),
                users.getIsActive(),
                users.getIsAdmin(),
                users.getJobId(),
                users.getCreatedAt()
        );
    }

}
