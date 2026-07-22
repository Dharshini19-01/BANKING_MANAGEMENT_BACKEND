package com.banking.system.mapper;

import com.banking.system.dto.LoanDTO;
import com.banking.system.entity.Loan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanMapper {

    @Mapping(source = "customer.customerId", target = "customerId")
    LoanDTO toDTO(Loan loan);

    @Mapping(target = "customer", ignore = true)
    Loan toEntity(LoanDTO loanDTO);
}
