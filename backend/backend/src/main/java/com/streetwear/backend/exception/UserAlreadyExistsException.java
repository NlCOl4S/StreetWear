package com.streetwear.backend.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String cedula){
        super("User already exists with cedula: " + cedula);
    }
}
