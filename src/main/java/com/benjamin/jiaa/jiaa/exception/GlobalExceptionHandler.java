package com.benjamin.jiaa.jiaa.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 400 - Bad Request (client error)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    // 500 - Internal Server Error (file conversion failure)
    @ExceptionHandler(FileConversionException.class)
    public ResponseEntity<?> handleFileConversion(FileConversionException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("File conversion failed: " + ex.getMessage());
    }

    // 400 - Bad Request (client error)
    @ExceptionHandler(ImageReadException.class)
    public ResponseEntity<?> handleImageRead(ImageReadException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Unable to read image: " + ex.getMessage());
    }

    // 500 - Internal Server Error (webhook callback failure)
    @ExceptionHandler(KafkaWebhookException.class)
    public ResponseEntity<?> handleKafkaWebhook(KafkaWebhookException ex) {
        return ResponseEntity
                 .status(HttpStatus.INTERNAL_SERVER_ERROR)
                 .body("Webhook callback failed: " + ex.getMessage());
    } 

    // Fallback for anything else
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneral(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error analyzing image: " + ex.getMessage());
    }
}

