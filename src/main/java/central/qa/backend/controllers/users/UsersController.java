package central.qa.backend.controllers.users;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.service.users.UsersService;

@RestController 
@RequestMapping ("/auth/users")
public class UsersController {
    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping ("/create")
    public ResponseWrapperDTO cadastrarUsuarios(@RequestBody UserRequestDTO requestDTO) throws Exception {
        return usersService.cadastrarUsuario(requestDTO);
    }

    @GetMapping("/list")
    public DataApiResponseDTO<List<UserDataResponseDTO>> listarTodosUsuarios() throws Exception {
        return usersService.listarTodosUsuarios();
    }

    @GetMapping("/list/{id}")
    public DataApiResponseDTO<UserDataResponseDTO> listarUsuarioPorId(@PathVariable Long id) throws Exception {
        return usersService.listarUsuarioPorId(id);
    }

    @PutMapping ("/update/{id}")
    public DataApiResponseDTO<UserDataResponseDTO> atualizarUsuario(@PathVariable Long id, @RequestBody UserRequestDTO requestDTO) throws Exception {
        return usersService.atualizarUsuario(id, requestDTO);
    }
}
