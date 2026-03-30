package com.bank.accountservice.response;

import com.bank.accountservice.dto.UserDto;
import com.bank.accountservice.enums.AccountStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {

    private Long accountId;
    private String accountNumber;
    private BigDecimal balance;
    private AccountStatus status;
    private UserDto user;
}