package central.qa.backend.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/auth/users/create").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/users/list", "/auth/users/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/users").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/users/list/*").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/auth/users/update/*").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/auth/users/update").permitAll()
                        .anyRequest().authenticated())

                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/auth/users/create",
                        "/auth/users/update/**"));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Retorna a implementação do BCrypt
    }
}