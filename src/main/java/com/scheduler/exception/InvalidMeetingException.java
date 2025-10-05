package com.scheduler.exception;

public class InvalidMeetingException extends RuntimeException {
    public InvalidMeetingException(String message) {
        super(message);
    }
}
