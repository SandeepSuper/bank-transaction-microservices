package com.bank.accountservice.service;

import com.bank.accountservice.dto.UserDto;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallback implements UserClient {

    @Override
    public UserDto getUserById(Long id) {
        UserDto fallbackUser = new UserDto();
        fallbackUser.setId(id);
        fallbackUser.setUsername("System");
        fallbackUser.setEmail("system@bank.com");
        fallbackUser.setStatus("OFFLINE");
        return fallbackUser;
    }
}
