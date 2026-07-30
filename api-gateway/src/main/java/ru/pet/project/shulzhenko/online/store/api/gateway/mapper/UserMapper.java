package ru.pet.project.shulzhenko.online.store.api.gateway.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;

/**
 * Маппер из Dto в Entity и обратно
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Метод преобразования Entity в Dto
     * @param user Entity сущность пользователя
     * @return UserDtoResponse Dto сущность пользователя
     */
    UserDtoResponse toDto(User user);

    /**
     * Метод преобразования Dto в Entity
     * @param dto Dto сущность пользователя
     * @return User Entity сущность пользователя
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    User toEntity(UserCredentialsRequestDto dto);
}