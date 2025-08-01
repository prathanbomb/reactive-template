package com.example.reactivetemplate.service.impl;

import com.example.reactivetemplate.dto.UserDto;
import com.example.reactivetemplate.dto.UserRegistrationDto;
import com.example.reactivetemplate.exception.EmailAlreadyExistsException;
import com.example.reactivetemplate.exception.UserNotFoundException;
import com.example.reactivetemplate.mapper.UserMapper;
import com.example.reactivetemplate.model.User;
import com.example.reactivetemplate.repository.UserRepository;
import com.example.reactivetemplate.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<UserDto> getUserDetails(String username) {
        return userRepository.findByUsername(username)
            .map(userMapper::toDto)
            .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)));
    }

    @Override
    public Mono<UserDto> registerUser(UserRegistrationDto registrationDto) {
        return userRepository.existsByEmail(registrationDto.getEmail())
            .flatMap(exists -> {
                if (exists) {
                    return Mono.error(new EmailAlreadyExistsException("Email already in use: " + registrationDto.getEmail()));
                }
                return Mono.fromCallable(() -> {
                    User user = new User();
                    user.setUsername(registrationDto.getUsername());
                    user.setEmail(registrationDto.getEmail());
                    user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
                    return user;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(userRepository::save)
                .map(userMapper::toDto);
            });
    }
}