package com.example.gestione_ordini.exceptions;

public class AccessDeniedException extends RuntimeException{
    public AccessDeniedException(String message) {super(message);}
}
