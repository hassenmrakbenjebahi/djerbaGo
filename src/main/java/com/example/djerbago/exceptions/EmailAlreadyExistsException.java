package com.example.djerbago.exceptions;

import lombok.Getter;

@Getter
public class EmailAlreadyExistsException extends RuntimeException{
    private final String email;

    public EmailAlreadyExistsException(String email) {
        super(String.format("Email '%s' is already registered", email));
        this.email = email;
    }
}
