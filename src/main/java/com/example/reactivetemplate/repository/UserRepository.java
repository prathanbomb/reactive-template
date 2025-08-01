package com.example.reactivetemplate.repository;

import com.example.reactivetemplate.model.User;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Locale;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Integer> {
    Mono<Boolean> existsByEmail(String email);

    Mono<User> findByUsername(String username);
}