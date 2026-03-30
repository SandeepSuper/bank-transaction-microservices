package com.bank.transactionservice.controller;

import com.bank.transactionservice.dto.TransactionRequestDto;
import com.bank.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/transfer")
@RequiredArgsConstructor
public class TransferController {

    private final TransactionService transferService;

    @PostMapping
    public String transfer(@Valid @RequestBody TransactionRequestDto transactionRequestDto) {
        System.out.println("oooooooooooooo");
        transferService.transfer(transactionRequestDto);
        return "Transfer Successful";
    }

}
