package com.xius.librarybuilder.exception;

public class SessionNotFoundException
        extends RuntimeException {

    public SessionNotFoundException(
            String message) {

        super(message);
    }
}