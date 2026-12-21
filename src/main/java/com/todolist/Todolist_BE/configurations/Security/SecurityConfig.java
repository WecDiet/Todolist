package com.todolist.Todolist_BE.configurations.Security;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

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

            // 1. Tìm theo username: mọi role đều được phép
            Optional<User> byUsername = iUserRepository.findByUsername(identifier);
            if (byUsername.isPresent()) {
                return byUsername.get();
            }

            // 2. Tìm theo email: chỉ chấp nhận ROLE_USER
            return iUserRepository.findByEmail(identifier)
                    .filter(u -> u.getRole() != null
                            && "ROLE_USER".equalsIgnoreCase(u.getRole().getName()))
                    .orElseThrow(() ->
                            new UsernameNotFoundException("User not found: " + identifier));
        };
    }
}
