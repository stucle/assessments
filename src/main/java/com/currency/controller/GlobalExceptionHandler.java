package com.currency.controller;

import com.currency.domain.dto.error.ClientError;
import com.currency.domain.exception.ClientErrorException;
import com.currency.domain.exception.SystemErrorException;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Hidden
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ClientErrorException.class})
    public ResponseEntity<?> handleException(ClientErrorException e) {
        return ResponseEntity.badRequest().body(new ClientError("invalid request"));
    }

    @ExceptionHandler({SystemErrorException.class})
    public ResponseEntity<?> handleException(SystemErrorException e) {
        return ResponseEntity.internalServerError().body("Internal server error");
    }

}
