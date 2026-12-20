package central.qa.backend.controllers.users;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.LoginRequestDTO;
import central.qa.backend.dto.users.TokenResponseDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.service.auth.AuthService;
import central.qa.backend.service.users.UsersService;

@ExtendWith(MockitoExtension.class)
class UsersControllerTest {

    @Mock
    private UsersService usersService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private UsersController usersController;

    @Test
    void loginDelegatesCredentialsToTheAuthenticationService() {
        LoginRequestDTO request = new LoginRequestDTO("user@example.com", "Secret123!");
        TokenResponseDTO response = new TokenResponseDTO("signed-token", "Bearer", 900);
        when(authService.login(request)).thenReturn(response);

        assertSame(response, usersController.login(request));

        verify(authService).login(request);
    }

    @Test
    void createDelegatesTheRequestToTheService() throws Exception {
        UserRequestDTO request = request();
        ResponseWrapperDTO response = new ResponseWrapperDTO();
        when(usersService.cadastrarUsuario(request)).thenReturn(response);

        assertSame(response, usersController.cadastrarUsuarios(request));

        verify(usersService).cadastrarUsuario(request);
    }

    @Test
    void listDelegatesToTheService() throws Exception {
        DataApiResponseDTO<List<UserDataResponseDTO>> response = new DataApiResponseDTO<>();
        when(usersService.listarTodosUsuarios()).thenReturn(response);

        assertSame(response, usersController.listarTodosUsuarios());

        verify(usersService).listarTodosUsuarios();
    }

    @Test
    void getByIdDelegatesTheIdToTheService() throws Exception {
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        Jwt jwt = jwt("user@example.com", List.of("ROLE_USER"));
        when(usersService.listarUsuarioPorId(19L, "user@example.com", false)).thenReturn(response);

        assertSame(response, usersController.listarUsuarioPorId(19L, jwt));

        verify(usersService).listarUsuarioPorId(19L, "user@example.com", false);
    }

    @Test
    void updateDelegatesTheIdAndRequestToTheService() throws Exception {
        UserRequestDTO request = request();
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        Jwt jwt = jwt("user@example.com", List.of("ROLE_USER"));
        when(usersService.atualizarUsuario(19L, request, "user@example.com", false)).thenReturn(response);

        assertSame(response, usersController.atualizarUsuario(19L, request, jwt));

        verify(usersService).atualizarUsuario(19L, request, "user@example.com", false);
    }

    private Jwt jwt(String email, List<String> roles) {
        Instant now = Instant.now();
        return Jwt.withTokenValue("signed-token")
                .header("alg", "HS256")
                .subject(email)
                .claim("roles", roles)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();
    }

    private UserRequestDTO request() {
        return new UserRequestDTO("Example User", "example@example.com", "Secret123!", 1L);
    }
}
