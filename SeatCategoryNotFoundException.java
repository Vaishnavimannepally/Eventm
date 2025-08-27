package com.myproject.exception;

public class SeatCategoryNotFoundException extends RuntimeException {

    public SeatCategoryNotFoundException(String message) {
        super(message);
    }

    public SeatCategoryNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
