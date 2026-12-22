package central.qa.backend.service.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.entity.jobs.Jobs;
import central.qa.backend.entity.users.Users;
import central.qa.backend.exception.ConflitoException;
import central.qa.backend.exception.EntidadeNaoProcessavelException;
import central.qa.backend.exception.ForbiddenException;
import central.qa.backend.mapper.users.UsersMapper;
import central.qa.backend.repository.jobs.JobsRepository;
import central.qa.backend.repository.users.UsersRepository;

@ExtendWith(MockitoExtension.class)
class UsersServiceTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private JobsRepository jobsRepository;

    @Mock
    private UsersMapper usersMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UsersService usersService;

    @BeforeEach
    void setUp() {
        usersService = new UsersService(
                usersRepository,
                jobsRepository,
                usersMapper,
                passwordEncoder,
                "admin@example.com",
                "ConfiguredReset123!");
    }

    @Test
    void cadastrarUsuarioPersistsEncodedPassword() throws Exception {
        UserRequestDTO request = request("example@example.com");
        Users user = new Users();
        Jobs job = Jobs.builder().id(request.jobId()).build();
        ResponseWrapperDTO response = new ResponseWrapperDTO();

        when(usersRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(jobsRepository.findById(request.jobId())).thenReturn(Optional.of(job));
        when(usersMapper.toEntity(request, job)).thenReturn(user);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(usersRepository.save(user)).thenReturn(user);
        when(usersMapper.toResponseDTO(user)).thenReturn(response);

        ResponseWrapperDTO result = usersService.cadastrarUsuario(request);

        assertSame(response, result);
        assertEquals("encoded-password", user.getPassword());
        verify(usersRepository).save(user);
    }

    @Test
    void cadastrarUsuarioRejectsExistingEmailWithoutSaving() {
        UserRequestDTO request = request("example@example.com");
        when(usersRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThrows(ConflitoException.class, () -> usersService.cadastrarUsuario(request));

        verify(usersRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void cadastrarUsuarioRejectsAnUnknownJobWithoutSaving() {
        UserRequestDTO request = request("example@example.com");
        when(usersRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(jobsRepository.findById(request.jobId())).thenReturn(Optional.empty());

        assertThrows(EntidadeNaoProcessavelException.class, () -> usersService.cadastrarUsuario(request));

        verify(usersRepository, never()).save(any());
    }

    @Test
    void cadastrarUsuarioRejectsTheConfiguredAdminEmail() {
        assertThrows(ConflitoException.class, () -> usersService.cadastrarUsuario(request("ADMIN@example.com")));

        verify(usersRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(usersRepository, never()).save(any());
    }

    @Test
    void listarTodosUsuariosMapsFoundUsers() throws Exception {
        Users user = user(7L, "example@example.com");
        UserDataResponseDTO userDto = new UserDataResponseDTO();
        List<UserDataResponseDTO> usersDto = List.of(userDto);
        DataApiResponseDTO<List<UserDataResponseDTO>> response = new DataApiResponseDTO<>();
        when(usersRepository.findAll()).thenReturn(List.of(user));
        when(usersMapper.toUserDataDTO(user)).thenReturn(userDto);
        when(usersMapper.toApiResponseDTO(usersDto)).thenReturn(response);

        assertSame(response, usersService.listarTodosUsuarios());

        verify(usersMapper).toUserDataDTO(user);
        verify(usersMapper).toApiResponseDTO(usersDto);
    }

    @Test
    void listarTodosUsuariosRejectsAnEmptyRepository() {
        when(usersRepository.findAll()).thenReturn(List.of());

        assertThrows(EntidadeNaoProcessavelException.class, () -> usersService.listarTodosUsuarios());
    }

    @Test
    void listarUsuarioPorIdMapsTheFoundUser() throws Exception {
        Users user = user(7L, "example@example.com");
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        when(usersRepository.findById(7L)).thenReturn(Optional.of(user));
        when(usersMapper.toUserResponseDTO(user)).thenReturn(response);

        assertSame(response, usersService.listarUsuarioPorId(7L, user.getEmail(), false));
    }

    @Test
    void listarUsuarioPorIdRejectsAnUnknownId() {
        when(usersRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(
                EntidadeNaoProcessavelException.class,
                () -> usersService.listarUsuarioPorId(404L, "example@example.com", false));
    }

    @Test
    void listarUsuarioPorIdRejectsAnotherUsersEmail() {
        Users user = user(7L, "example@example.com");
        when(usersRepository.findById(7L)).thenReturn(Optional.of(user));

        assertThrows(
                ForbiddenException.class,
                () -> usersService.listarUsuarioPorId(7L, "other@example.com", false));
    }

    @Test
    void atualizarUsuarioAllowsTheCurrentEmailAndPersistsEncodedPassword() throws Exception {
        Users user = user(7L, "example@example.com");
        UserRequestDTO request = request("example@example.com");
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        when(usersRepository.findById(7L)).thenReturn(Optional.of(user));
        when(usersRepository.findByEmailIgnoreCase(request.email())).thenReturn(Optional.of(user));
        when(jobsRepository.findById(request.jobId()))
                .thenReturn(Optional.of(Jobs.builder().id(request.jobId()).build()));
        when(passwordEncoder.encode(request.password())).thenReturn("updated-hash");
        when(usersRepository.save(user)).thenReturn(user);
        when(usersMapper.toUserResponseDTO(user)).thenReturn(response);

        assertSame(response, usersService.atualizarUsuario(7L, request, user.getEmail()));

        assertEquals(request.name(), user.getName());
        assertEquals(request.email(), user.getEmail());
        assertEquals(request.jobId(), user.getJobId().getId());
        assertEquals("updated-hash", user.getPassword());
        assertNotNull(user.getUpdatedAt());
        verify(usersRepository).save(user);
    }

    @Test
    void atualizarUsuarioAllowsAnEmailNotYetInUse() throws Exception {
        Users user = user(7L, "old@example.com");
        UserRequestDTO request = request("new@example.com");
        when(usersRepository.findById(7L)).thenReturn(Optional.of(user));
        when(usersRepository.findByEmailIgnoreCase(request.email())).thenReturn(Optional.empty());
        when(jobsRepository.findById(request.jobId()))
                .thenReturn(Optional.of(Jobs.builder().id(request.jobId()).build()));
        when(passwordEncoder.encode(request.password())).thenReturn("updated-hash");
        when(usersRepository.save(user)).thenReturn(user);
        when(usersMapper.toUserResponseDTO(user)).thenReturn(new DataApiResponseDTO<>());

        usersService.atualizarUsuario(7L, request, user.getEmail());

        assertEquals(request.email(), user.getEmail());
        verify(usersRepository).save(user);
    }

    @Test
    void atualizarUsuarioRejectsAnEmailOwnedByAnotherUser() {
        Users user = user(7L, "first@example.com");
        Users otherUser = user(8L, "second@example.com");
        UserRequestDTO request = request(otherUser.getEmail());
        when(usersRepository.findById(7L)).thenReturn(Optional.of(user));
        when(usersRepository.findByEmailIgnoreCase(request.email())).thenReturn(Optional.of(otherUser));

        assertThrows(
                ConflitoException.class,
                () -> usersService.atualizarUsuario(7L, request, user.getEmail()));

        verify(usersRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void atualizarUsuarioRejectsAnUnknownId() {
        when(usersRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(
                EntidadeNaoProcessavelException.class,
                () -> usersService.atualizarUsuario(404L, request("example@example.com"), "example@example.com"));
    }

    @Test
    void resetarPasswordPersistsTheConfiguredDefaultPassword() throws Exception {
        Users user = user(7L, "example@example.com");
        DataApiResponseDTO<UserDataResponseDTO> response = new DataApiResponseDTO<>();
        when(usersRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("ConfiguredReset123!")).thenReturn("reset-password-hash");
        when(usersRepository.save(user)).thenReturn(user);
        when(usersMapper.toUserResponseDTO(user)).thenReturn(response);

        assertSame(response, usersService.resetarPassword(
                user.getEmail(), true, "admin@example.com"));

        assertEquals("reset-password-hash", user.getPassword());
        assertNotNull(user.getUpdatedAt());
        verify(usersRepository).save(user);
    }

    private UserRequestDTO request(String email) {
        return new UserRequestDTO("Example User", email, "Secret123!", 1L);
    }

    private Users user(Long id, String email) {
        return Users.builder()
                .id(id)
                .name("Existing User")
                .email(email)
                .password("old-hash")
                .isActive(true)
                .isAdmin(false)
                .jobId(Jobs.builder().id(1L).build())
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();
    }
}
