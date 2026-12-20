package cinema;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    // Учебные аккаунты для локальной демонстрации.
    @Bean
    public InMemoryUserDetailsManager users() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "{bcrypt}" + encoder.encode("movie-demo");
        String adminPassword = "{bcrypt}" + encoder.encode("screen-demo");
        return new InMemoryUserDetailsManager(
                User.withUsername("viewer").password(password).roles("VIEWER").build(),
                User.withUsername("guest").password(password).roles("VIEWER").build(),
                User.withUsername("admin").password(adminPassword).roles("ADMIN").build());
    }

    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/buy/**", "/library", "/video/**").hasRole("VIEWER")
                .anyRequest().authenticated());
        http.formLogin(withDefaults());
        http.logout(withDefaults());
        return http.build();
    }
}
