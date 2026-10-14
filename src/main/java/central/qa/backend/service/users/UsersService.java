package central.qa.backend.service.users;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import central.qa.backend.dto.users.CreateUsersRequestDTO;
import central.qa.backend.dto.users.CreateUsersResponseDTO;
import central.qa.backend.entity.users.Users;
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

    public CreateUsersResponseDTO cadastrarUsuario(CreateUsersRequestDTO requestDTO) {
        //1 - Instanciar um objeto Users a partir do DTO usando o mapper
        Users usuario = usersMapper.toEntity(requestDTO);
        //2 - Criptografar a senha usando o PasswordEncoder
        String senhaCriptografada = passwordEncoder.encode(requestDTO.password());
        usuario.setPassword(senhaCriptografada);
        //3 - Salvar o usuário no banco de dados
        Users usuarioSalvo = usersRepository.save(usuario);
        //4 - Retornar o DTO de resposta usando o mapper
        return usersMapper.toDTO(usuarioSalvo);
    }

}
