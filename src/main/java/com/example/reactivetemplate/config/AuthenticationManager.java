package com.example.reactivetemplate.config;

import com.example.reactivetemplate.service.TokenService;
import com.example.reactivetemplate.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthenticationManager implements ReactiveAuthenticationManager {

    private final JwtUtil jwtUtil;
    private final ReactiveUserDetailsService userDetailsService;
    private final TokenService tokenService;

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String authToken = authentication.getCredentials().toString();
        
        return Mono.just(authToken)
                .filter(jwtUtil::validateToken)
                .flatMap(token -> {
                    String jti = jwtUtil.getJtiFromToken(token);
                    String username = jwtUtil.getUsernameFromToken(token);
                    
                    return tokenService.validateToken(jti)
                            .filter(valid -> valid)
                            .flatMap(valid -> userDetailsService.findByUsername(username))
                            .map(userDetails -> new UsernamePasswordAuthenticationToken(
                                    userDetails, authToken, userDetails.getAuthorities()
                            ));
                });
    }
}