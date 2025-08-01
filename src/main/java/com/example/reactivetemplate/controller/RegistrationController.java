package com.example.reactivetemplate.controller;

import com.example.reactivetemplate.dto.UserDto;
import com.example.reactivetemplate.dto.UserRegistrationDto;
import com.example.reactivetemplate.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserDto> register(@Valid @RequestBody UserRegistrationDto registrationDto) {
        return userService.registerUser(registrationDto);
    }
}