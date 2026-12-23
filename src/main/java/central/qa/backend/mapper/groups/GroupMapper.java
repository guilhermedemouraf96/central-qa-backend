package central.qa.backend.mapper.groups;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseTransactionStatusDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.groups.GroupRequestDTO;
import central.qa.backend.dto.groups.GroupResponseDTO;
import central.qa.backend.entity.groups.Groups;

@Component 
public class GroupMapper {


    public Groups toEntity(GroupRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        Groups group = new Groups();
        group.setName(dto.name());
        group.setDescription(dto.description());
        group.setIsActive(true);
        group.setCreatedAt(now);
        return group;
    }

    public ResponseWrapperDTO toResponseDTO(Groups group) {
        if(group == null) {
            return null;
        }

        ResponseTransactionStatusDTO<UUID> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        statusDTO.setId(group.getId());
        ResponseWrapperDTO responseWrapper = new ResponseWrapperDTO();
        responseWrapper.setResponse(statusDTO);
        return responseWrapper;
    }

    public GroupResponseDTO toGroupDataDTO(Groups groups) {
        return new GroupResponseDTO(
                groups.getId(),
                groups.getName(),
                groups.getDescription(),
                groups.getIsActive(),
                groups.getCreatedAt().toString());
    }

    public DataApiResponseDTO<List<GroupResponseDTO>> toGroupResponseDTO(Groups groups) {
        return toApiResponseDTO(List.of(toGroupDataDTO(groups)));
    }

    public DataApiResponseDTO<List<GroupResponseDTO>> toApiResponseDTO(List<GroupResponseDTO> data) {
        ResponseTransactionStatusDTO<UUID> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        return new DataApiResponseDTO<>(statusDTO, data);
    }

    public DataApiResponseDTO<GroupResponseDTO> toGroupDataDTO(GroupResponseDTO groupDataDTO) {
        ResponseTransactionStatusDTO<UUID> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        return new DataApiResponseDTO<>(statusDTO, groupDataDTO);
    }

}
