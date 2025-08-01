package com.example.reactivetemplate.controller;

import com.example.reactivetemplate.dto.UserDto;
import com.example.reactivetemplate.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public Mono<UserDto> getUserDetails(Authentication authentication) {
        return userService.getUserDetails(authentication.getName());
    }
}