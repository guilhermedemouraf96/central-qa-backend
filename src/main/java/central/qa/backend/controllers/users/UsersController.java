package central.qa.backend.controllers.users;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.service.users.UsersService;

@RestController 
@RequestMapping ("/auth/users")
@Tag(name = "Usuários", description = "Operações de cadastro e consulta de usuários")
public class UsersController {
    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping ("/create")
    @Operation(summary = "Cadastrar usuário")
    public ResponseWrapperDTO cadastrarUsuarios(@Valid @RequestBody UserRequestDTO requestDTO) throws Exception {
        return usersService.cadastrarUsuario(requestDTO);
    }

    @GetMapping("/list")
    @Operation(summary = "Listar usuários")
    public DataApiResponseDTO<List<UserDataResponseDTO>> listarTodosUsuarios() throws Exception {
        return usersService.listarTodosUsuarios();
    }

    @GetMapping("/list/{id}")
    @Operation(summary = "Consultar usuário por ID")
    public DataApiResponseDTO<UserDataResponseDTO> listarUsuarioPorId(@PathVariable Long id) throws Exception {
        return usersService.listarUsuarioPorId(id);
    }

    @PutMapping ("/update/{id}")
    @Operation(summary = "Atualizar usuário")
    public DataApiResponseDTO<UserDataResponseDTO> atualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO requestDTO) throws Exception {
        return usersService.atualizarUsuario(id, requestDTO);
    }
}
