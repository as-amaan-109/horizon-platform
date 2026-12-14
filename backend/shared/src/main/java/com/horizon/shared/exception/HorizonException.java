package com.horizon.shared.exception;

import com.horizon.shared.constants.ErrorCodes;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class HorizonException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
    private final Object details;

    public HorizonException(String message, String errorCode, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.details = null;
    }

    public HorizonException(String message, String errorCode, HttpStatus httpStatus, Object details) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.details = details;
    }

    public static HorizonException validationError(String message) {
        return new HorizonException(message, ErrorCodes.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, null);
    }

    public static HorizonException validationError(String message, Object details) {
        return new HorizonException(message, ErrorCodes.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, details);
    }

    public static HorizonException unauthorized(String message) {
        return new HorizonException(message, ErrorCodes.UNAUTHORIZED, HttpStatus.UNAUTHORIZED);
    }

    public static HorizonException forbidden(String message) {
        return new HorizonException(message, ErrorCodes.FORBIDDEN, HttpStatus.FORBIDDEN);
    }

    public static HorizonException notFound(String message) {
        return new HorizonException(message, ErrorCodes.NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    public static HorizonException conflict(String message) {
        return new HorizonException(message, ErrorCodes.CONFLICT, HttpStatus.CONFLICT);
    }

    public static HorizonException internalError(String message) {
        return new HorizonException(message, ErrorCodes.INTERNAL_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static HorizonException tokenExpired() {
        return new HorizonException("Token has expired", ErrorCodes.TOKEN_EXPIRED, HttpStatus.UNAUTHORIZED);
    }

    public static HorizonException tokenInvalid() {
        return new HorizonException("Invalid token", ErrorCodes.TOKEN_INVALID, HttpStatus.UNAUTHORIZED);
    }

    public static HorizonException rateLimitExceeded() {
        return new HorizonException("Rate limit exceeded", ErrorCodes.RATE_LIMIT_EXCEEDED, HttpStatus.TOO_MANY_REQUESTS);
    }
}