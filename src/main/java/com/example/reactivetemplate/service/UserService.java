package com.example.reactivetemplate.service;

import com.example.reactivetemplate.dto.UserDto;
import com.example.reactivetemplate.dto.UserRegistrationDto;
import reactor.core.publisher.Mono;

public interface UserService {
    Mono<UserDto> getUserDetails(String username);
    Mono<UserDto> registerUser(UserRegistrationDto registrationDto);
}
