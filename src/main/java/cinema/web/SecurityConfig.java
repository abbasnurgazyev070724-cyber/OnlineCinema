package cinema.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    InMemoryUserDetailsManager users(@Value("${cinema.admin-password}") String admin,
                                     @Value("${cinema.viewer-password}") String viewer) {
        var encoder = new BCryptPasswordEncoder();
        String password = "{bcrypt}" + encoder.encode(viewer);
        return new InMemoryUserDetailsManager(
            User.withUsername("admin").password("{bcrypt}" + encoder.encode(admin)).roles("ADMIN").build(),
            User.withUsername("viewer").password(password).roles("VIEWER").build(),
            User.withUsername("guest").password(password).roles("VIEWER").build());
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .requestMatchers("/api/library/**").hasRole("VIEWER")
            .anyRequest().permitAll())
            .formLogin(form -> form
                .successHandler((request, response, auth) -> response.setStatus(204))
                .failureHandler((request, response, error) -> response.setStatus(401)))
            .logout(logout -> logout.logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .exceptionHandling(errors -> errors.authenticationEntryPoint(
                (request, response, error) -> response.setStatus(401)))
            .build();
    }
}
