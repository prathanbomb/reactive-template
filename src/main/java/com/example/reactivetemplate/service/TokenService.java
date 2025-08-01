package com.example.reactivetemplate.service;

import reactor.core.publisher.Mono;

public interface TokenService {
    Mono<Boolean> storeToken(String jti, String username, String token);
    Mono<Boolean> validateToken(String jti);
    Mono<Boolean> deleteToken(String jti);
    Mono<Boolean> deleteAllUserTokens(String username);
}