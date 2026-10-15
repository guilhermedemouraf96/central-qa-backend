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
import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.UserDataDTO;
import central.qa.backend.dto.users.UserResponseWrapper;
import central.qa.backend.service.users.UsersService;

@RestController 
@RequestMapping ("/auth/users")
public class UsersController {
    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping ("/create")
    public UserResponseWrapper cadastrarUsuarios(@RequestBody CreateUsersRequestDTO requestDTO) throws Exception {
        return usersService.cadastrarUsuario(requestDTO);
    }

    @GetMapping("/list")
    public DataApiResponseDTO<List<UserDataDTO>> listarTodosUsuarios() throws Exception {
        return usersService.listarTodosUsuarios();
    }

    @GetMapping("/list/{id}")
    public DataApiResponseDTO<UserDataDTO> listarUsuarioPorId(@PathVariable Long id) throws Exception {
        return usersService.listarUsuarioPorId(id);
    }

    @PutMapping ("/update/{id}")
    public DataApiResponseDTO<UserDataDTO> atualizarUsuario(@PathVariable Long id, @RequestBody CreateUsersRequestDTO requestDTO) throws Exception {
        return usersService.atualizarUsuario(id, requestDTO);
    }
}
