package central.qa.backend.controllers.users;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.service.users.UsersService;

@ExtendWith(MockitoExtension.class)
class UsersControllerTest {

    @Mock
    private UsersService usersService;

    @InjectMocks
    private UsersController usersController;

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
        when(usersService.listarUsuarioPorId(19L)).thenReturn(response);

        assertSame(response, usersController.listarUsuarioPorId(19L));

        verify(usersService).listarUsuarioPorId(19L);
    }

    @Test
    void updateDelegatesTheIdAndRequestToTheService() throws Exception {
        UserRequestDTO request = request();
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        when(usersService.atualizarUsuario(19L, request)).thenReturn(response);

        assertSame(response, usersController.atualizarUsuario(19L, request));

        verify(usersService).atualizarUsuario(19L, request);
    }

    private UserRequestDTO request() {
        return new UserRequestDTO("Example User", "example@example.com", "Secret123!", 1L);
    }
}
