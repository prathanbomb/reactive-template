package com.example.reactivetemplate.controller;

import com.example.reactivetemplate.dto.AuthRequest;
import jakarta.validation.Valid;
import com.example.reactivetemplate.dto.AuthResponse;
import com.example.reactivetemplate.repository.UserRepository;
import com.example.reactivetemplate.service.TokenService;
import com.example.reactivetemplate.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    @PostMapping("/login")
    public Mono<ResponseEntity<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        return userRepository.findByUsername(request.getUsername())
                .flatMap(userDetails -> 
                    Mono.fromCallable(() -> passwordEncoder.matches(request.getPassword(), userDetails.getPassword()))
                        .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic())
                        .filter(matches -> matches)
                        .map(matches -> userDetails)
                )
                .flatMap(userDetails -> {
                    String token = jwtUtil.generateToken(userDetails);
                    String jti = jwtUtil.getJtiFromToken(token);
                    return tokenService.storeToken(jti, userDetails.getUsername(), token)
                            .map(stored -> ResponseEntity.ok(new AuthResponse(token)));
                })
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()));
    }
    
    @PostMapping("/logout")
    public Mono<ResponseEntity<Void>> logout(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && 
            authentication.getCredentials() != null) {
            String token = authentication.getCredentials().toString();
            String jti = jwtUtil.getJtiFromToken(token);
            return tokenService.deleteToken(jti)
                    .map(deleted -> ResponseEntity.ok().<Void>build())
                    .defaultIfEmpty(ResponseEntity.ok().build());
        }
        return Mono.just(ResponseEntity.ok().build());
    }
    
    @PostMapping("/logout-all")
    public Mono<ResponseEntity<Void>> logoutAll(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return tokenService.deleteAllUserTokens(authentication.getName())
                    .map(deleted -> ResponseEntity.ok().<Void>build())
                    .defaultIfEmpty(ResponseEntity.ok().build());
        }
        return Mono.just(ResponseEntity.ok().build());
    }
}