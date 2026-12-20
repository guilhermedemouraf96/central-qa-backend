package central.qa.backend.security;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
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
    private final String adminEmail;

    public UsersUserDetailsService(
            UsersRepository usersRepository,
            @Value("${app.security.admin.email}") String adminEmail) {
        this.usersRepository = usersRepository;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = usersRepository.findByEmailIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        boolean isAdmin = Boolean.TRUE.equals(user.getIsAdmin())
                && user.getEmail().equalsIgnoreCase(adminEmail);
        String authority = isAdmin ? "ROLE_ADMIN" : "ROLE_USER";

        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(authority)
                .disabled(!Boolean.TRUE.equals(user.getIsActive()))
                .build();
    }
}
