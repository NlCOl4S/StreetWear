package com.streetwear.backend.exception;

public class Auth0AccountAlreadyLinkedException extends RuntimeException {
    public Auth0AccountAlreadyLinkedException(String auth0Sub){
        super("User already exists with auth0 sub: " + auth0Sub);
    }
}
