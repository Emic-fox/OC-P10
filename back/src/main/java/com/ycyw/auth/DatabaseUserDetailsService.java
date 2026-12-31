package com.ycyw.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ycyw.users.User;
import com.ycyw.users.UserService;

import lombok.RequiredArgsConstructor;

/** Indique à Spring Security où trouver les utilisateurs. L'email sert d'identifiant. */
@Service
@RequiredArgsConstructor
class DatabaseUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) {
        try {
            User user = userService.getByEmail(email);
            return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                    .password(user.getPasswordHash())
                    .roles(user.getRole().name())
                    .build();
        } catch (ResponseStatusException e) {
            throw new UsernameNotFoundException(email, e);
        }
    }
}