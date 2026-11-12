package com.example.demo.exception;

public class BookingExpiredException extends RuntimeException {
    public BookingExpiredException(String message) { super(message); }
}