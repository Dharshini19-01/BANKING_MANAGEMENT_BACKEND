package com.banking.system.mapper;

import com.banking.system.dto.AccountDTO;
import com.banking.system.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    
    @Mapping(source = "customer.customerId", target = "customerId")
    @Mapping(target = "customerName", expression = "java(account.getCustomer() != null ? account.getCustomer().getFirstName() + \" \" + account.getCustomer().getLastName() : null)")
    AccountDTO toDTO(Account account);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    Account toEntity(AccountDTO accountDTO);
}
