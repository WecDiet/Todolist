package com.todolist.Todolist_BE.services.Auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.models.User;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.requests.UserRequest.RegisterAccount;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {
    
    
    private final AuthenticationManager authenticationManager;
    
    private final IUserRepository iUserRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserDetailsService userDetailsService;

    
    @Override
    @Transactional
    public boolean RegisterCustomer(RegisterAccount request) {

        if(!request.getPassword().equals(request.getConfirmPassword())){
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        if (iUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank() && iUserRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already in use");
        }


        iUserRepository.save(
                User.builder()
                    .firstName(request.getFirstName().trim())
                    .middleName(request.getMiddleName().trim())
                    .lastName(request.getLastName().trim())
                    .email(request.getEmail().trim().toLowerCase())
                    .phoneNumber(request.getPhoneNumber().trim())
                    .gender(request.getGender())
                    .password(passwordEncoder.encode(request.getPassword().trim()))
                    .status(true)
                    .role("ROLE_USER")
                    .build()
        );

        return true;
    }
    
}
