package com.bank.core.exception;

public class SaldoNoDisponibleException extends RuntimeException {
    public SaldoNoDisponibleException() {
        super("Saldo no disponible");
    }

    public SaldoNoDisponibleException(String message) {
        super(message);
    }

    public SaldoNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
