package central.qa.backend.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import central.qa.backend.entity.users.Users;
import central.qa.backend.repository.users.UsersRepository;

@Service
public class UsersUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository;

    public UsersUserDetailsService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = usersRepository.findByEmailIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        boolean isAdmin = Boolean.TRUE.equals(user.getIsAdmin());
        String authority = isAdmin ? "ROLE_ADMIN" : "ROLE_USER";

        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(authority)
                .disabled(!Boolean.TRUE.equals(user.getIsActive()))
                .build();
    }
}
