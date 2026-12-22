package central.qa.backend.controllers.users;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.LoginRequestDTO;
import central.qa.backend.dto.users.EmailAvailabilityRequestDTO;
import central.qa.backend.dto.users.EmailAvailabilityResponseDTO;
import central.qa.backend.dto.users.PasswordRequestDTO;
import central.qa.backend.dto.users.ResetPasswordRequestDTO;
import central.qa.backend.dto.users.TokenResponseDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.service.auth.AuthService;
import central.qa.backend.service.users.UsersService;

@RestController 
@RequestMapping ("/auth/users")
@Tag(name = "Usuários", description = "Operações de cadastro e consulta de usuários")
public class UsersController {
    private final UsersService usersService;
    private final AuthService authService;

    public UsersController(UsersService usersService, AuthService authService) {
        this.usersService = usersService;
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário")
    public TokenResponseDTO login(@Valid @RequestBody LoginRequestDTO requestDTO) {
        return authService.login(requestDTO);
    }

    @PostMapping("/check-email")
    @Operation(summary = "Verificar disponibilidade de e-mail")
    public EmailAvailabilityResponseDTO verificarDisponibilidadeEmail(
            @Valid @RequestBody EmailAvailabilityRequestDTO requestDTO) {
        return new EmailAvailabilityResponseDTO(
                usersService.isEmailAvailable(requestDTO.email()),
                usersService.emailExists(requestDTO.email()));
    }

    @PostMapping ("/create")
    @Operation(summary = "Cadastrar usuário")
    public ResponseWrapperDTO cadastrarUsuarios(@Valid @RequestBody UserRequestDTO requestDTO) throws Exception {
        return usersService.cadastrarUsuario(requestDTO);
    }

    @GetMapping("/list")
    @Operation(summary = "Listar usuários")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<List<UserDataResponseDTO>> listarTodosUsuarios() throws Exception {
        return usersService.listarTodosUsuarios();
    }

    @GetMapping("/list/{id}")
    @Operation(summary = "Consultar usuário por ID")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<UserDataResponseDTO> listarUsuarioPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) throws Exception {
        return usersService.listarUsuarioPorId(id, jwt.getSubject(), isAdmin(jwt));
    }

    @PutMapping ("/update/{id}")
    @Operation(summary = "Atualizar usuário")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<UserDataResponseDTO> atualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO requestDTO,
            @AuthenticationPrincipal Jwt jwt) throws Exception {
        return usersService.atualizarUsuario(id, requestDTO, jwt.getSubject());
    }

    @PutMapping("/change-password")
    @Operation(summary = "Alterar senha do usuário")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<UserDataResponseDTO> alterarPassword(
            @Valid @RequestBody PasswordRequestDTO passwordDTO,
            @AuthenticationPrincipal Jwt jwt) throws Exception {
        return usersService.alterarPassword(passwordDTO.oldPassword(), passwordDTO.newPassword(), jwt.getSubject());
    }

    @PutMapping("/reset-password")
    @Operation(summary = "Resetar senha do usuário")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<UserDataResponseDTO> resetarPassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ResetPasswordRequestDTO requestDTO) throws Exception {
        return usersService.resetarPassword(requestDTO.email(), isAdmin(jwt), jwt.getSubject());
    }

    private boolean isAdmin(Jwt jwt) {
        return jwt.getClaimAsStringList("roles").contains("ROLE_ADMIN");
    }
}
