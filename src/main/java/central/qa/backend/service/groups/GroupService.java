package central.qa.backend.service.groups;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.groups.GroupRequestDTO;
import central.qa.backend.dto.groups.GroupResponseDTO;
import central.qa.backend.entity.groups.Groups;
import central.qa.backend.exception.EntidadeNaoProcessavelException;
import central.qa.backend.mapper.groups.GroupMapper;
import central.qa.backend.repository.groups.GroupRepository;

@Service 
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;

    public GroupService(GroupRepository groupRepository, GroupMapper groupMapper) {
        this.groupRepository = groupRepository;
        this.groupMapper = groupMapper;
    }
    

   
    public ResponseWrapperDTO cadastrarGrupos(GroupRequestDTO requestDTO) throws Exception {

        // 2 - Cria a entidade Groups a partir do DTO (Envia o body requestDTO para o Mapper)
        Groups group = groupMapper.toEntity(requestDTO);
        group.setName(requestDTO.name());
        group.setDescription(requestDTO.description());

        // 3 - Salva o grupo no banco de dados e retorna o DTO de resposta (Envia a entidade Groups para o Mapper e retorna o DTO de resposta)
        return groupMapper.toResponseDTO(groupRepository.save(group));
    }

    public DataApiResponseDTO<List<GroupResponseDTO>> listarTodosGrupos(boolean isActive) throws Exception {
        if (isActive) {
            List<Groups> groups = groupRepository.findAll().stream()
                    .filter(Groups::getIsActive)
                    .toList();
            if (groups.isEmpty()) {
                throw new EntidadeNaoProcessavelException("Nenhum grupo ativo encontrado");
            }
            List<GroupResponseDTO> groupsDTO = groups.stream()
                    .map(groupMapper::toGroupDataDTO)
                    .toList();
            return groupMapper.toApiResponseDTO(groupsDTO);
        } else {
           
            List<Groups> groups = groupRepository.findAll();
            if (groups.isEmpty()) {
                throw new EntidadeNaoProcessavelException("Nenhum grupo encontrado");
            }
            List<GroupResponseDTO> groupsDTO = groups.stream()
                    .map(groupMapper::toGroupDataDTO)
                    .toList();
            return groupMapper.toApiResponseDTO(groupsDTO);

        }
    }
    
    public GroupResponseDTO atualizarGrupo(UUID id, GroupRequestDTO requestDTO) throws Exception {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Grupo não encontrado"));

        group.setName(requestDTO.name());
        group.setDescription(requestDTO.description());

        Groups updatedGroup = groupRepository.save(group);
        return groupMapper.toGroupDataDTO(updatedGroup);
    }

    public GroupResponseDTO desativarGrupo(UUID id) throws Exception {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Grupo não encontrado"));

        group.setIsActive(false);

        Groups updatedGroup = groupRepository.save(group);
        return groupMapper.toGroupDataDTO(updatedGroup);
    }

    public GroupResponseDTO ativarGrupo(UUID id) throws Exception {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Grupo não encontrado"));

        group.setIsActive(true);

        Groups updatedGroup = groupRepository.save(group);
        return groupMapper.toGroupDataDTO(updatedGroup);
    }

    public DataApiResponseDTO<GroupResponseDTO> deletarGrupo(UUID id) throws Exception {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Grupo não encontrado"));

        groupRepository.delete(group);
        return groupMapper.toGroupDataDTO(groupMapper.toGroupDataDTO(group));
    }

}



