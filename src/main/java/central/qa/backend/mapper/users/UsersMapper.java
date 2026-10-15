package central.qa.backend.mapper.users;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.UserDataDTO;
import central.qa.backend.dto.users.UserResponseWrapper;
import central.qa.backend.dto.users.UserTransactionStatusDTO;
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
        users.setIsAdmin(false);
        users.setJobId(dto.jobId());
        users.setCreatedAt(now);
        users.setUpdatedAt(null);
        return users;
    }

    public UserResponseWrapper toResponseDTO(Users users) {
        if(users == null) {
            return null;
        }

        UserTransactionStatusDTO statusDTO = new UserTransactionStatusDTO();
        statusDTO.setStatus(true);
        statusDTO.setId(users.getId());
        UserResponseWrapper responseWrapper = new UserResponseWrapper();
        responseWrapper.setResponse(statusDTO);
        return responseWrapper;
    }

    public UserDataDTO toUserDataDTO(Users users) {
        return new UserDataDTO(
                users.getId(),
                users.getName(),
                users.getEmail(),
                users.getIsActive(),
                users.getIsAdmin(),
                users.getJobId(),
                users.getCreatedAt().toString(),
                users.getUpdatedAt() != null ? users.getUpdatedAt().toString() : null);
    }

    public DataApiResponseDTO<UserDataDTO> toUserResponseDTO(Users users) {
        return toApiResponseDTO(toUserDataDTO(users));
    }

    public <T> DataApiResponseDTO<T> toApiResponseDTO(T data) {
        UserTransactionStatusDTO statusDTO = new UserTransactionStatusDTO();
        statusDTO.setStatus(true);
        return new DataApiResponseDTO<>(statusDTO, data);
    }
}
