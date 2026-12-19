package com.projectmanagement.exception;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.common.ErrorCode;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.exception.DepartmentNotFoundException;
import com.projectmanagement.exception.DuplicateDepartmentCodeException;
import com.projectmanagement.exception.DuplicateUserAccountException;
import com.projectmanagement.exception.InvalidDepartmentException;
import com.projectmanagement.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException exception) {
        return response(exception.getErrorCode(), exception.getMessage());
    }

    @ExceptionHandler({ForbiddenProjectOperationException.class})
    public ResponseEntity<ApiResponse<Void>> handleForbidden(RuntimeException exception) {
        return response(ErrorCode.NO_AUTH_ERROR, exception.getMessage());
    }

    @ExceptionHandler({DepartmentNotFoundException.class, ProjectNotFoundException.class,
            UserNotFoundException.class, InvalidDepartmentException.class})
    public ResponseEntity<ApiResponse<Void>> handleNotFound(RuntimeException exception) {
        return response(ErrorCode.NOT_FOUND_ERROR, exception.getMessage());
    }

    @ExceptionHandler({DuplicateDepartmentCodeException.class, DuplicateUserAccountException.class})
    public ResponseEntity<ApiResponse<Void>> handleConflict(RuntimeException exception) {
        return response(ErrorCode.CONFLICT_ERROR, exception.getMessage());
    }

    @ExceptionHandler(InvalidProjectDataException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidProjectData(InvalidProjectDataException exception) {
        return response(ErrorCode.PARAMS_ERROR, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse(ErrorCode.PARAMS_ERROR.message());
        return response(ErrorCode.PARAMS_ERROR, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(ErrorCode.PARAMS_ERROR.message());
        return response(ErrorCode.PARAMS_ERROR, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnknown(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure(ErrorCode.SYSTEM_ERROR.message()));
    }

    private ResponseEntity<ApiResponse<Void>> response(ErrorCode errorCode, String message) {
        HttpStatus status = switch (errorCode) {
            case NO_AUTH_ERROR -> HttpStatus.FORBIDDEN;
            case NOT_FOUND_ERROR -> HttpStatus.NOT_FOUND;
            case CONFLICT_ERROR -> HttpStatus.CONFLICT;
            case SYSTEM_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status)
                .body(ApiResponse.failure(message));
    }
}
