package com.todolist.Todolist_BE.configurations.Security;

import java.util.Collection;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthenticatedUser {
    private final UUID id;
    private final String username;
    private final Collection<? extends GrantedAuthority> authorities;
}
