package com.bank.accountservice.service;


import com.bank.accountservice.config.FeignConfig;
import com.bank.accountservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient(name = "AUTH-SERVICE")
@FeignClient(
        name = "AUTH-SERVICE",
        configuration = FeignConfig.class,
        fallback = UserClientFallback.class
)
public interface UserClient {

    @GetMapping("/api/auth/user/{id}")
    UserDto getUserById(@PathVariable("id") Long id);
}
