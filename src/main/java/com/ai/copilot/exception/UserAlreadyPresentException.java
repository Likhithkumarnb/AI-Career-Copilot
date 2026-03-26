package com.ai.copilot.exception;

public class UserAlreadyPresentException extends  RuntimeException{
    public UserAlreadyPresentException() {
        super();
    }

    public UserAlreadyPresentException(String message) {
        super(message);
    }

    public UserAlreadyPresentException(String message, Throwable cause) {
        super(message, cause);
    }

}
