package com.bank.user.dto;

import java.math.BigDecimal;

public class UserResponse {
    private Long id;
    private String username;
    private BigDecimal balance;

    public UserResponse(Long id, String username, BigDecimal balance) {
        this.id = id;
        this.username = username;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getBalance() {
        return balance;
    }

}
