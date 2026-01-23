package com.example.djerbago.exceptions;

import lombok.Getter;

@Getter
class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
