package central.qa.backend.mapper.users;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseTransactionStatusDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.entity.jobs.Jobs;
import central.qa.backend.entity.users.Users;

@Component 
public class UsersMapper {


    public Users toEntity(UserRequestDTO dto, Jobs job) {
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
        users.setJobId(job);
        users.setCreatedAt(now);
        users.setUpdatedAt(null);
        return users;
    }

    public ResponseWrapperDTO toResponseDTO(Users users) {
        if(users == null) {
            return null;
        }

        ResponseTransactionStatusDTO<Long> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        statusDTO.setId(users.getId());
        ResponseWrapperDTO responseWrapper = new ResponseWrapperDTO();
        responseWrapper.setResponse(statusDTO);
        return responseWrapper;
    }

    public UserDataResponseDTO toUserDataDTO(Users users) {
        return new UserDataResponseDTO(
                users.getId(),
                users.getName(),
                users.getEmail(),
                users.getIsActive(),
                users.getIsAdmin(),
                users.getJobId() != null ? users.getJobId().getId() : null,
                users.getCreatedAt().toString(),
                users.getUpdatedAt() != null ? users.getUpdatedAt().toString() : null);
    }

    public DataApiResponseDTO<UserDataResponseDTO> toUserResponseDTO(Users users) {
        return toApiResponseDTO(toUserDataDTO(users));
    }

    public <T> DataApiResponseDTO<T> toApiResponseDTO(T data) {
        ResponseTransactionStatusDTO<Long> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        return new DataApiResponseDTO<>(statusDTO, data);
    }
}
