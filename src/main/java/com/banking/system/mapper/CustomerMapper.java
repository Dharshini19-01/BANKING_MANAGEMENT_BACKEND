package com.banking.system.mapper;

import com.banking.system.dto.CustomerDTO;
import com.banking.system.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "password", ignore = true)
    CustomerDTO toDTO(Customer customer);

    @Mapping(target = "accounts", ignore = true)
    @Mapping(target = "loans", ignore = true)
    @Mapping(target = "user", ignore = true)
    Customer toEntity(CustomerDTO customerDTO);
}
