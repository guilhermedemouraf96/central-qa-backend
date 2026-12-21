package central.qa.backend.service.users;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.users.UserRequestDTO;
import central.qa.backend.dto.users.UserDataResponseDTO;
import central.qa.backend.entity.users.Users;
import central.qa.backend.exception.ConflitoException;
import central.qa.backend.exception.EntidadeNaoProcessavelException;
import central.qa.backend.exception.ForbiddenException;
import central.qa.backend.mapper.users.UsersMapper;
import central.qa.backend.repository.users.UsersRepository;


@Service 
public class UsersService {

    Logger logger = LoggerFactory.getLogger(UsersService.class);
    
    private final UsersRepository usersRepository;
    private final UsersMapper usersMapper;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;

    public UsersService(
            UsersRepository usersRepository,
            UsersMapper usersMapper,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin.email}") String adminEmail) {
        this.usersRepository = usersRepository;
        this.usersMapper = usersMapper;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = normalizeEmail(adminEmail);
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
        // 2 - Cria a entidade Users a partir do DTO (Envia o body requestDTO para o Mapper)
        Users usuario = usersMapper.toEntity(requestDTO);
        usuario.setEmail(email);

        // 3 - Criptografa a senha antes de salvar (Pega a senha e criptografa com o PasswordEncoder)
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
        
        // 4 - Salva o usuário no banco de dados e retorna o DTO de resposta (Envia a entidade Users para o Mapper e retorna o DTO de resposta)
        return usersMapper.toResponseDTO(usersRepository.save(usuario));
    }

    public boolean isEmailAvailable(String email) {
        String normalizedEmail = normalizeEmail(email);
        return !normalizedEmail.equals(adminEmail)
                && !usersRepository.existsByEmailIgnoreCase(normalizedEmail);
    }

    public boolean emailExists(String email) {
        return usersRepository.existsByEmailIgnoreCase(normalizeEmail(email));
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
            String authenticatedEmail,
            boolean isAdmin) throws Exception {
        
        // Verifica se o usuário existe no banco de dados
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        verifyCanAccess(usuario, authenticatedEmail, isAdmin);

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
        
        LocalDateTime now = LocalDateTime.now();
        // Atualiza a entidade existente
        usuario.setName(requestDTO.name());
        usuario.setEmail(updatedEmail);
        usuario.setJobId(requestDTO.jobId());
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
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

}
