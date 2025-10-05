package com.zrent.authentication.Configuration;
public class CustomError extends RuntimeException {
    private final int status;
    public CustomError(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
