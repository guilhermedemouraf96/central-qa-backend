package central.qa.backend.service.auth;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import central.qa.backend.entity.users.Users;
import central.qa.backend.repository.users.UsersRepository;

@Component
public class AdminUserInitializer implements ApplicationRunner {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]{5,}@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String initialPassword;

    public AdminUserInitializer(
            UsersRepository usersRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin.email}") String adminEmail,
            @Value("${app.security.admin.initial-password:}") String initialPassword) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        this.initialPassword = initialPassword;
        if (!EMAIL_PATTERN.matcher(this.adminEmail).matches()) {
            throw new IllegalStateException("APP_SECURITY_ADMIN_EMAIL must be configured with a valid email address");
        }
    }

    @Override
    public void run(ApplicationArguments args) {
        usersRepository.findByEmailIgnoreCase(adminEmail).ifPresentOrElse(user -> {
            if (!Boolean.TRUE.equals(user.getIsAdmin()) || !Boolean.TRUE.equals(user.getIsActive())) {
                throw new IllegalStateException(
                        "The configured admin account exists but is not active and marked as admin");
            }
        }, () -> createInitialAdmin());
    }

    private void createInitialAdmin() {
        if (initialPassword == null || initialPassword.length() < 12) {
            throw new IllegalStateException(
                    "APP_SECURITY_ADMIN_INITIAL_PASSWORD must contain at least 12 characters when bootstrapping the admin");
        }

        Users admin = Users.builder()
                .name("Central QA Administrator")
                .email(adminEmail)
                .password(passwordEncoder.encode(initialPassword))
                .isActive(true)
                .isAdmin(true)
                .createdAt(LocalDateTime.now())
                .build();
        usersRepository.save(admin);
    }
}
