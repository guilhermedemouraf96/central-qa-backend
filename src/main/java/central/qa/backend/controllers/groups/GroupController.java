package central.qa.backend.controllers.groups;

import java.util.List;
import java.util.UUID;

import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.groups.GroupRequestDTO;
import central.qa.backend.dto.groups.GroupResponseDTO;
import central.qa.backend.service.groups.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import jakarta.validation.Valid;

@RequestMapping("/groups")
@RestController
@Tags(@Tag(name = "Grupos", description = "Operações de cadastro e consulta de grupos"))
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }
    
    @PostMapping("/create")
    @Operation(summary = "Cadastrar grupos de trabalho")
    public ResponseWrapperDTO createGroup(@Valid @RequestBody GroupRequestDTO groupRequestDTO) throws Exception {
        return groupService.cadastrarGrupos(groupRequestDTO);
    }
    
    @GetMapping
    @Operation(summary = "Listar todos os grupos de trabalho")
    public DataApiResponseDTO<List<GroupResponseDTO>> listAllGroups(@Param("isActive") boolean isActive) throws Exception {
        return groupService.listarTodosGrupos(isActive);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Atualizar grupo de trabalho")
    public GroupResponseDTO updateGroup(@PathVariable UUID id, @Valid @RequestBody GroupRequestDTO groupRequestDTO) throws Exception {
        return groupService.atualizarGrupo(id, groupRequestDTO);
    }

    @PutMapping("/deactivate/{id}")
    @Operation(summary = "Desativar grupo de trabalho")
    public GroupResponseDTO deactivateGroup(@PathVariable UUID id) throws Exception {
        return groupService.desativarGrupo(id);
    }

    @PutMapping("/activate/{id}")
    @Operation(summary = "Ativar grupo de trabalho")
    public GroupResponseDTO activateGroup(@PathVariable UUID id) throws Exception {
        return groupService.ativarGrupo(id);
    }

    @PutMapping("/delete/{id}")
    @Operation(summary = "Excluir grupo de trabalho")
    public DataApiResponseDTO<GroupResponseDTO> deleteGroup(@PathVariable UUID id) throws Exception {
        return groupService.deletarGrupo(id);
    }

}
