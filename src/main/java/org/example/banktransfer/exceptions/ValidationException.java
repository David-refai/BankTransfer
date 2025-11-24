package org.example.banktransfer.exceptions;


public class ValidationException extends BusinessException {
    public ValidationException(String message) {
        super(message);
    }
}