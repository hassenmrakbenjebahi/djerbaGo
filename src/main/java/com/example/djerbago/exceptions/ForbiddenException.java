package com.example.djerbago.exceptions;

import lombok.Getter;

@Getter
public class ForbiddenException extends RuntimeException {
    private final String requiredRole;
    private final String currentRole;

    public ForbiddenException(String message, String requiredRole, String currentRole) {
        super(message);
        this.requiredRole = requiredRole;
        this.currentRole = currentRole;
    }
}
