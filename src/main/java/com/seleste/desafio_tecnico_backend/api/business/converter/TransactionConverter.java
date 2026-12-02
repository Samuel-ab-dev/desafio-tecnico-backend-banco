package com.seleste.desafio_tecnico_backend.api.business.converter;

import com.seleste.desafio_tecnico_backend.api.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.api.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface TransactionConverter {
    //request converter
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sender", source = "sender")
    @Mapping(target = "receiver", source = "receiver")
    TransactionEntity toTransactionEntity(TransactionInDTO dto,
                                          UserEntity sender,
                                          UserEntity receiver);

    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "receiverId", source = "receiver.id")
    TransactionInDTO toTransactionInDTO(TransactionEntity entity);

    default List<TransactionEntity> toTransactionEntityList(List<TransactionInDTO> dto,
                                                            UserEntity sender,
                                                            UserEntity receiver) {

        if (dto == null) {
            return null;
        }

        return dto.stream()
                .map(item -> toTransactionEntity(item, sender, receiver))
                .toList();
    }

    List<TransactionInDTO> toTransactionInDTOList(List<TransactionEntity> entity);

    //response converter
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sender", source = "sender")
    @Mapping(target = "receiver", source = "receiver")
    TransactionEntity toTransactionEntity(TransactionOutDTO dto,
                                          UserEntity sender,
                                          UserEntity receiver);

    TransactionOutDTO toTransactionOutDTO(TransactionEntity entity);

    List<TransactionOutDTO> toTransactionOutDTOList(List<TransactionEntity> entity);

}
