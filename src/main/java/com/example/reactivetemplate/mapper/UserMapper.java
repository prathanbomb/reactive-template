package com.example.reactivetemplate.mapper;

import com.example.reactivetemplate.dto.UserDto;
import com.example.reactivetemplate.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(UserDto dto);
}