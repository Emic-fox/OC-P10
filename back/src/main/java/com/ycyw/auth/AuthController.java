package com.ycyw.auth;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ycyw.users.UserResponse;
import com.ycyw.users.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class AuthController {

    private final UserService userService;

    @GetMapping("/api/auth/me")
    UserResponse me(Principal principal) {
        return UserResponse.from(userService.getByEmail(principal.getName()));
    }
}