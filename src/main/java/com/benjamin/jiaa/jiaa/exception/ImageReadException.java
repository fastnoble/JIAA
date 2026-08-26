package com.benjamin.jiaa.jiaa.exception;

public class ImageReadException extends RuntimeException {

    public ImageReadException(String message) {
        super(message);
    }

    public ImageReadException(String message, Throwable cause) {
        super(message, cause);
    }

}
