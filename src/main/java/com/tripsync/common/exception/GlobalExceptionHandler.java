package com.tripsync.common.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.tripsync.common.dto.ErrorResponse;
import com.tripsync.user.exception.DuplicateEmailException;
import com.tripsync.user.exception.InvalidPasswordException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler
{
	//409
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(
            DuplicateEmailException ex,
            HttpServletRequest request)
    {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request,
                Map.of()
        );
    }

    
    //400
    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPassword(
            InvalidPasswordException ex,
            HttpServletRequest request)
    {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request,
                Map.of()
        );
    }
    
    @ExceptionHandler({
        BadCredentialsException.class,
        AccountStatusException.class,
        UsernameNotFoundException.class
})
public ResponseEntity<ErrorResponse> handleLoginFailure(
        HttpServletRequest request)
{
    return buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Invalid email or password",
            request,
            Map.of()
    );
}

    
    // Handle ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException ex,
            HttpServletRequest request)
    {
        HttpStatus status = HttpStatus.resolve(
                ex.getStatusCode().value()
        );

        if (status == null)
        {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        String message = ex.getReason();

        if (status.is5xxServerError())
        {
            message = "Unable to complete the operation";
        }
        else if (message == null || message.isBlank())
        {
            message = status.getReasonPhrase();
        }

        return buildErrorResponse(
                status,
                message,
                request,
                Map.of()
        );
    }

    
    
    
    //400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request)
    {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> {

                    errors.putIfAbsent(
                            error.getField(),
                            error.getDefaultMessage()
                    );

                });

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                errors
        );
    }

    
    //400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request)
    {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or missing JSON request body",
                request,
                Map.of()
        );
    }

    
    //409/500
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseError(
            DataIntegrityViolationException ex,
            HttpServletRequest request)
    {
        if (isDuplicateEmailConstraint(ex))
        {
            return buildErrorResponse(
                    HttpStatus.CONFLICT,
                    "Email already registered",
                    request,
                    Map.of()
            );
        }

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to complete the operation",
                request,
                Map.of()
        );
    }
    
    

    private boolean isDuplicateEmailConstraint(Throwable ex)
    {
        Throwable cause = ex;

        while (cause != null)
        {
            if (cause instanceof
                    org.hibernate.exception.ConstraintViolationException violation)
            {
                String name = violation.getConstraintName();

                if (name != null)
                {
                    String constraint = name.replace("`", "")
                            .replace("\"", "");

                    if (constraint.equalsIgnoreCase("uk_users_email")
                            || constraint.equalsIgnoreCase(
                                    "users.uk_users_email"))
                    {
                        return true;
                    }
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
    
    
    
    

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> validationErrors)
    {
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                validationErrors
        );

        return ResponseEntity.status(status)
                .body(response);
    }
}