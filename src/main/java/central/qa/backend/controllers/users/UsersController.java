package central.qa.backend.controllers.users;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.CreateUsersResponseDTO;
import central.qa.backend.service.users.UsersService;

@RestController 
@RequestMapping ("/auth/users")
public class UsersController {
    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping ("/create")
    public CreateUsersResponseDTO cadastrarUsuarios(@RequestBody CreateUsersRequestDTO requestDTO) {
        return usersService.cadastrarUsuario(requestDTO);
    }

}
