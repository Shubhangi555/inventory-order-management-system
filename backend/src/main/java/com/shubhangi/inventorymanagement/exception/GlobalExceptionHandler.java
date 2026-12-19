package com.shubhangi.inventorymanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import com.shubhangi.inventorymanagement.exception.DuplicateResourceException;
import com.shubhangi.inventorymanagement.dto.ApiErrorResponse;
import com.shubhangi.inventorymanagement.exception.InsufficientStockException;

// @RestControllerAdvice makes this a centralized exception handler for REST controllers.
@RestControllerAdvice
public class GlobalExceptionHandler{

    // tells Spring which method should handle a particular exception.
    @ExceptionHandler(EmailAlreadyExistsException.class)
        public ResponseEntity<ProblemDetail> handleEmailAlreadyExists(
            EmailAlreadyExistsException exception
        ){
            // ProblemDetail is Spring's built-in structure for standardized API error responses.
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
            );

            problem.setTitle("Email Already Exists");

            // ResponseEntity lets us control the HTTP status and response body.
            return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleResourceNotFound(
                ResourceNotFoundException exception
        ) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.NOT_FOUND,
                    exception.getMessage()
            );

            problem.setTitle("Resource Not Found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ProblemDetail> handleValidationErrors(
                MethodArgumentNotValidException exception
        ) {
            String errors = exception.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .collect(Collectors.joining(", "));

            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    errors
            );

            problem.setTitle("Validation Failed");

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(problem);
        }

        @ExceptionHandler(DuplicateResourceException.class)
public ResponseEntity<ApiErrorResponse> handleDuplicateResource(
        DuplicateResourceException exception
) {
    ApiErrorResponse error = new ApiErrorResponse(
            HttpStatus.CONFLICT.value(),
            exception.getMessage()
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
}

        // Handle stock deduction requests that exceed available inventory.
        @ExceptionHandler(InsufficientStockException.class)
        public ResponseEntity<ApiErrorResponse> handleInsufficientStock(
                InsufficientStockException exception
        ) {
        ApiErrorResponse error = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                exception.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
        }

        // Handle invalid business operations, such as invalid order status transitions.
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
                IllegalArgumentException exception
        ) {
        ApiErrorResponse error = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                exception.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
        }
}