package com.ankit.studentmanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.ankit.studentmanagement.dto.response.ErrorResponse;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class)
   public ResponseEntity<ErrorResponse> handleStudentNotFoundException(StudentNotFoundException studentNotFoundException, HttpServletRequest request){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                studentNotFoundException.getMessage(),
                List.of(),
                request.getRequestURI()
        );
        return
                ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(errorResponse);


    }
    @ExceptionHandler(StudentEmailAlreadyExistsException.class)

    public ResponseEntity<ErrorResponse> handleStudentEmailAlreadyExistsException(StudentEmailAlreadyExistsException studentEmailAlreadyExistsException, HttpServletRequest request){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                studentEmailAlreadyExistsException.getMessage(),
                List.of(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    @ExceptionHandler(StudentNotFoundWithEmail.class)
    public ResponseEntity<ErrorResponse> handleStudentNotFoundWithEmail(StudentNotFoundWithEmail er, HttpServletRequest request){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                er.getMessage(),
                List.of(),
                request.getRequestURI()
        );
        return
                ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(errorResponse);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException methodArgumentNotValidException, HttpServletRequest request) {
        var bindingResult = methodArgumentNotValidException.getBindingResult();
        //var means automatically assign the data tyoe based on the methodArgumentNotValidException.getBindingResult;
        List<FieldError> fieldError = bindingResult.getFieldErrors();
        List<String> errors = fieldError.stream()
                .map(FieldError::getDefaultMessage)
                .toList();
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation Failed",
                errors,
                request.getRequestURI()
        );
        return
                ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(errorResponse);
    }
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request
    ) {
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                List.of(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}

