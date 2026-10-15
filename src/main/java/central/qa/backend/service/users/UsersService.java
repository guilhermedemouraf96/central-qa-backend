package central.qa.backend.service.users;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.UserDataDTO;
import central.qa.backend.dto.users.UserResponseWrapper;
import central.qa.backend.entity.users.Users;
import central.qa.backend.exception.ConflitoException;
import central.qa.backend.exception.EntidadeNaoProcessavelException;
import central.qa.backend.mapper.users.UsersMapper;
import central.qa.backend.repository.users.UsersRepository;


@Service 
public class UsersService {
    private final UsersRepository usersRepository;
    private final UsersMapper usersMapper;
    private final PasswordEncoder passwordEncoder;

    public UsersService(
            UsersRepository usersRepository,
            UsersMapper usersMapper,
            PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.usersMapper = usersMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseWrapper cadastrarUsuario(CreateUsersRequestDTO requestDTO) throws Exception {
        if (usersRepository.existsByEmail(requestDTO.email())) {
            throw new ConflitoException("Email inserido já cadastrado");
        }

        Users usuario = usersMapper.toEntity(requestDTO);
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
        
        return usersMapper.toResponseDTO(usersRepository.save(usuario));
    }

    public DataApiResponseDTO<List<UserDataDTO>> listarTodosUsuarios() throws Exception {
        List<Users> usuarios = usersRepository.findAll();
        if (usuarios.isEmpty()) {
            throw new EntidadeNaoProcessavelException("Nenhum usuário encontrado");
        }
        List<UserDataDTO> usuariosDTO = usuarios.stream()
                .map(usersMapper::toUserDataDTO)
                .toList();
        return usersMapper.toApiResponseDTO(usuariosDTO);
    }

    public DataApiResponseDTO<UserDataDTO> listarUsuarioPorId(Long id) throws Exception {
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        return usersMapper.toUserResponseDTO(usuario);
    }

    public DataApiResponseDTO<UserDataDTO> atualizarUsuario(Long id, CreateUsersRequestDTO requestDTO) throws Exception {
        Users usuario = usersRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum usuário encontrado com o ID: " + id));
        
        // Validação de e-mail única e corrigida para não dar conflito com o próprio usuário
        usersRepository.findByEmail(requestDTO.email()).ifPresent(usuarioExistente -> {
            if (!usuarioExistente.getId().equals(id)) {
                throw new ConflitoException("Email inserido já cadastrado por outro usuário");
            }
        });

        LocalDateTime now = LocalDateTime.now();
        // Atualiza a entidade existente
        usuario.setName(requestDTO.name());
        usuario.setEmail(requestDTO.email());
        usuario.setJobId(requestDTO.jobId());
        usuario.setPassword(passwordEncoder.encode(requestDTO.password()));
        usuario.setUpdatedAt(now);

        return usersMapper.toUserResponseDTO(usersRepository.save(usuario));
    }

}
