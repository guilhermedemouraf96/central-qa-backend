package central.qa.backend.service.users;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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


@Service 
public class UsersService {
    
    private final UsersRepository usersRepository;
    private final JobsRepository jobsRepository;
    private final UsersMapper usersMapper;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String defaultResetPassword;

    public UsersService(
            UsersRepository usersRepository,
            JobsRepository jobsRepository,
            UsersMapper usersMapper,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin.email}") String adminEmail,
            @Value("${app.security.password-reset-default}") String defaultResetPassword) {
        this.usersRepository = usersRepository;
        this.jobsRepository = jobsRepository;
        this.usersMapper = usersMapper;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = normalizeEmail(adminEmail);
        this.defaultResetPassword = defaultResetPassword;
    }

    public ResponseWrapperDTO cadastrarUsuario(UserRequestDTO requestDTO) throws Exception {
        String email = normalizeEmail(requestDTO.email());
        if (email.equals(adminEmail)) {
            throw new ConflitoException("O e-mail administrativo está reservado");
        }
        // 1 - Verifica se o e-mail já está cadastrado
        if (usersRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Email inserido já cadastrado");
        }
        Jobs job = findJob(requestDTO.jobId());
        // 2 - Cria a entidade Users a partir do DTO (Envia o body requestDTO para o Mapper)
        Users usuario = usersMapper.toEntity(requestDTO, job);
        usuario.setEmail(email);

        // 3 - Criptografa a senha antes de salvar (Pega a senha e criptografa com o PasswordEncoder)
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
        
        // 4 - Salva o usuário no banco de dados e retorna o DTO de resposta (Envia a entidade Users para o Mapper e retorna o DTO de resposta)
        return usersMapper.toResponseDTO(usersRepository.save(usuario));
    }

    public DataApiResponseDTO<List<UserDataResponseDTO>> listarTodosUsuarios() throws Exception {
        List<Users> usuarios = usersRepository.findAll();
        if (usuarios.isEmpty()) {
            throw new EntidadeNaoProcessavelException("Nenhum usuário encontrado");
        }
        List<UserDataResponseDTO> usuariosDTO = usuarios.stream()
                .map(usersMapper::toUserDataDTO)
                .toList();
        return usersMapper.toApiResponseDTO(usuariosDTO);
    }

    public DataApiResponseDTO<UserDataResponseDTO> listarUsuarioPorId(
            Long id,
            String authenticatedEmail,
            boolean isAdmin) throws Exception {
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        verifyCanAccess(usuario, authenticatedEmail, isAdmin);
        return usersMapper.toUserResponseDTO(usuario);
    }

    public DataApiResponseDTO<UserDataResponseDTO> atualizarUsuario(
            Long id,
            UserRequestDTO requestDTO,
            String authenticatedEmail
            ) throws Exception {
        
        // Verifica se o usuário existe no banco de dados
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        verifyCanAccess(usuario, authenticatedEmail, false);

        String updatedEmail = normalizeEmail(requestDTO.email());
        if (usuario.getEmail().equalsIgnoreCase(adminEmail) && !updatedEmail.equals(adminEmail)) {
            throw new ForbiddenException("O e-mail administrativo configurado não pode ser alterado");
        }
        
        // Validação de e-mail única e corrigida para não dar conflito com o próprio usuário
        usersRepository.findByEmailIgnoreCase(updatedEmail).ifPresent(usuarioExistente -> {
            if (!usuarioExistente.getId().equals(id)) {
                throw new ConflitoException("Email inserido já cadastrado por outro usuário");
            }
        });
        Jobs job = findJob(requestDTO.jobId());
        
        LocalDateTime now = LocalDateTime.now();
        // Atualiza a entidade existente
        usuario.setName(requestDTO.name());
        usuario.setEmail(updatedEmail);
        usuario.setJobId(job);
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
        usuario.setUpdatedAt(now);

        return usersMapper.toUserResponseDTO(usersRepository.save(usuario));
    }

    public DataApiResponseDTO<UserDataResponseDTO> deletarUsuario(
            Long id,
            String authenticatedEmail,
            boolean isAdmin) throws Exception {
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        verifyCanAccess(usuario, authenticatedEmail, isAdmin);
        usersRepository.delete(usuario);
        return usersMapper.toUserResponseDTO(usuario);
    }

    public DataApiResponseDTO<UserDataResponseDTO> alterarPassword(
            String oldPassword,
            String newPassword,
            String authenticatedEmail
            ) throws Exception {
            Users usuario = usersRepository.findByEmailIgnoreCase(authenticatedEmail)
                    .orElseThrow(() -> new EntidadeNaoProcessavelException(
                            "Nenhum usuário encontrado com o e-mail: " + authenticatedEmail));
        verifyCanAccess(usuario, authenticatedEmail, false);
        if (!passwordEncoder.matches(oldPassword, usuario.getPassword()) || oldPassword.equals(newPassword) || newPassword.equals("NovaSenha@123")) {
            throw new ForbiddenException("Senha antiga incorreta ou nova senha é igual à antiga");
        }
        LocalDateTime now = LocalDateTime.now();
        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuario.setUpdatedAt(now);
        return usersMapper.toUserResponseDTO(usersRepository.save(usuario));
    }

    public DataApiResponseDTO<UserDataResponseDTO> resetarPassword(
            String email,
            boolean isAdmin,
            String authenticatedEmail
            ) throws Exception {
        if (defaultResetPassword == null || defaultResetPassword.isBlank()) {
            throw new IllegalStateException("APP_SECURITY_PASSWORD_RESET_DEFAULT must be configured");
        }
        Users usuario = usersRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o e-mail: " + email));
        verifyCanAccess(usuario, authenticatedEmail, isAdmin);
        LocalDateTime now = LocalDateTime.now();
        usuario.setPassword(passwordEncoder.encode(defaultResetPassword));
        usuario.setUpdatedAt(now);
        return usersMapper.toUserResponseDTO(usersRepository.save(usuario));
    }

    private void verifyCanAccess(Users target, String authenticatedEmail, boolean isAdmin) {
        if (!isAdmin && !target.getEmail().equalsIgnoreCase(authenticatedEmail)) {
            throw new ForbiddenException("Você não tem permissão para acessar este usuário");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Jobs findJob(Long jobId) {
        return jobsRepository.findById(jobId)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum job encontrado com o ID: " + jobId));
    }

    public boolean isEmailAvailable(String email) {
        String normalizedEmail = normalizeEmail(email);
        return !normalizedEmail.equals(adminEmail)
                && !usersRepository.existsByEmailIgnoreCase(normalizedEmail);
    }

    public boolean emailExists(String email) {
        return usersRepository.existsByEmailIgnoreCase(normalizeEmail(email));
    }

}
