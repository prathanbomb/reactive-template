package com.example.reactivetemplate.service.impl;

import com.example.reactivetemplate.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final ReactiveRedisTemplate<String, Object> redisTemplate;
    
    @Value("${jwt.expiration.ms}")
    private Long tokenExpiration;

    private static final String TOKEN_PREFIX = "auth:token:jti:";
    private static final String USER_TOKENS_PREFIX = "auth:user:tokens:";

    @Override
    public Mono<Boolean> storeToken(String jti, String username, String token) {
        String tokenKey = TOKEN_PREFIX + jti;
        String userTokensKey = USER_TOKENS_PREFIX + username;
        
        // Store token with JTI as key
        Mono<Boolean> storeToken = redisTemplate.opsForValue()
                .set(tokenKey, token, Duration.ofMillis(tokenExpiration));
        
        // Add JTI to user's token set for tracking multiple sessions
        Mono<Long> addToUserTokens = redisTemplate.opsForSet()
                .add(userTokensKey, jti)
                .doOnNext(count -> 
                    redisTemplate.expire(userTokensKey, Duration.ofMillis(tokenExpiration))
                        .subscribe()
                );
        
        return storeToken.zipWith(addToUserTokens)
                .map(tuple -> tuple.getT1())
                .doOnSuccess(result -> log.debug("Token stored with JTI: {} for user: {}", jti, username))
                .doOnError(error -> log.error("Error storing token with JTI: {} for user: {}", jti, username, error));
    }

    @Override
    public Mono<Boolean> validateToken(String jti) {
        String key = TOKEN_PREFIX + jti;
        return redisTemplate.hasKey(key)
                .doOnNext(exists -> {
                    if (!exists) {
                        log.debug("Token validation failed for JTI: {}", jti);
                    }
                });
    }

    @Override
    public Mono<Boolean> deleteToken(String jti) {
        String key = TOKEN_PREFIX + jti;
        return redisTemplate.delete(key)
                .map(count -> count > 0L)
                .doOnSuccess(result -> {
                    if (result) {
                        log.info("Token deleted for JTI: {}", jti);
                    }
                })
                .doOnError(error -> log.error("Error deleting token for JTI: {}", jti, error));
    }

    @Override
    public Mono<Boolean> deleteAllUserTokens(String username) {
        String userTokensKey = USER_TOKENS_PREFIX + username;
        
        return redisTemplate.opsForSet()
                .members(userTokensKey)
                .cast(String.class)
                .flatMap(jti -> deleteToken(jti))
                .then(redisTemplate.delete(userTokensKey))
                .map(count -> count > 0L)
                .doOnSuccess(result -> {
                    if (result) {
                        log.info("All tokens deleted for user: {}", username);
                    }
                })
                .doOnError(error -> log.error("Error deleting all tokens for user: {}", username, error));
    }
}