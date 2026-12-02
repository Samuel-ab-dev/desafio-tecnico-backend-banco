package com.seleste.desafio_tecnico_backend.api.business.converter;

import com.seleste.desafio_tecnico_backend.api.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserConverter {
    //request converter
    @Mapping(target = "id", ignore = true)
    UserEntity toUserEntity(UserInDTO dto);

    UserInDTO toUserInDto(UserEntity entity);

    List<UserEntity> toUserEntityList(List<UserInDTO> dto);

    List<UserInDTO> toUserInDtoList(List<UserEntity> entity);

    //response converter
    UserEntity toUserEntity(UserOutDTO dto);

    UserOutDTO toUserOutDto(UserEntity entity);

    List<UserOutDTO> toUserOutDTOList(List<UserEntity> entity);
}
