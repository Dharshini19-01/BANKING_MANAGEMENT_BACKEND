package com.banking.system.mapper;

import com.banking.system.dto.TransactionDTO;
import com.banking.system.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(source = "account.accountId", target = "accountId")
    TransactionDTO toDTO(Transaction transaction);

    @Mapping(target = "account", ignore = true)
    Transaction toEntity(TransactionDTO transactionDTO);
}
