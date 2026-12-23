package com.todolist.Todolist_BE.configurations.Security;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.todolist.Todolist_BE.models.User;
import com.todolist.Todolist_BE.repositories.IUserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
public class SecurityConfig {
    private final IUserRepository iUserRepository;

    @Bean
    public UserDetailsService userDetailsService(){
        return login -> {
            String identifier = login == null ? "" : login.trim();

            // Chỉ có một role nên không cần kiểm tra role: đăng nhập bằng username hoặc email đều được
            return iUserRepository.findByUsername(identifier)
                    .or(() -> iUserRepository.findByEmail(identifier))
                    .orElseThrow(() ->
                            new UsernameNotFoundException("User not found: " + identifier));
        };
    }


    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
