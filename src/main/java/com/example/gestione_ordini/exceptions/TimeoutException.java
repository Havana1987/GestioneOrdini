package com.example.gestione_ordini.exceptions;

public class TimeoutException extends RuntimeException{
    public TimeoutException(String message) {
        super(message);
    }
}
