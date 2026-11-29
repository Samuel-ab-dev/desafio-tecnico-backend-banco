package com.seleste.desafio_tecnico_backend.business.converter;

import com.seleste.desafio_tecnico_backend.business.request.TransactionInDTO;
import com.seleste.desafio_tecnico_backend.business.request.UserInDTO;
import com.seleste.desafio_tecnico_backend.business.response.TransactionOutDTO;
import com.seleste.desafio_tecnico_backend.business.response.UserOutDTO;
import com.seleste.desafio_tecnico_backend.entities.TransactionEntity;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionConverter {
    //request converter
    TransactionEntity toTransactionEntity(TransactionInDTO dto);

    TransactionInDTO toTransactionInDTO(TransactionEntity entity);

    List<TransactionEntity> toTransactionEntityList(List<TransactionInDTO> dto);

    List<TransactionInDTO> toTransactionInDTOList(List<TransactionEntity> entity);

    //response converter
    TransactionEntity toTransactionEntity(TransactionOutDTO dto);

    TransactionOutDTO toTransactionOutDTO(TransactionEntity entity);

    List<TransactionOutDTO> toUserOutDTOList(List<TransactionEntity> entity);

}
