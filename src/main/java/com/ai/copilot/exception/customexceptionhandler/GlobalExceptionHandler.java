package com.ai.copilot.exception.customexceptionhandler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.ai.copilot.exception.CustomException;
import com.ai.copilot.exception.UserAlreadyPresentException;
import com.ai.copilot.exception.UserIdNotFoundException;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jdk.jshell.spi.ExecutionControl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailSendException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import javax.naming.AuthenticationException;
import javax.naming.ServiceUnavailableException;
import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeoutException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private HttpServletRequest request;

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final List<ExceptionLog> exceptionLogs = new ArrayList<>();

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorDetails> handleNullPointerException(NullPointerException ex){
        ErrorDetails errorDetails = new ErrorDetails("Null value encountered where it's not allowed");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails,HttpStatus.OK);
    }
    @ExceptionHandler(FileAlreadyExistsException.class)
    public ResponseEntity<ErrorDetails> handleNullPointerException(FileAlreadyExistsException ex){
        ErrorDetails errorDetails = new ErrorDetails("File with name already found,Try to have new file");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails,HttpStatus.OK);
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(NoResourceFoundException ex){
        ErrorResponse errorDetails = new ErrorResponse("No static resource found", request.getRequestURI(),(long)HttpStatus.NOT_FOUND.value(), LocalDateTime.now());
        logException(ex,request);
        return new ResponseEntity<>(errorDetails,HttpStatus.NOT_FOUND);
    }

//    @ExceptionHandler(IllegalArgumentException.class)
//    public ResponseEntity<ErrorDetails> handleIllegalArgumentException(IllegalArgumentException ex) {
//        ErrorDetails errorDetails = new ErrorDetails("Invalid argument provided");
//        logException(ex, request);
//        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
//    }
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleFileNotFoundException(FileNotFoundException ex) {
        ErrorDetails errorDetails = new ErrorDetails("File not found");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleUsernameNotFoundException(UsernameNotFoundException ex) {
        ErrorDetails errorDetails = new ErrorDetails("user does not exist in context");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorDetails> handleNoSuchElementException(NoSuchElementException ex) {
        ErrorDetails errorDetails = new ErrorDetails("No such element found"+ ex.getMessage());
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
//    @ExceptionHandler(SQLException.class)
//    public ResponseEntity<ErrorDetails> handleSQLException(SQLException ex) {
//        ErrorDetails errorDetails = new ErrorDetails("Database error occurred");
//        logException(ex, request);
//        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
//    }
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleSQLException(MissingServletRequestPartException ex) {
        ErrorResponse errorDetails = new ErrorResponse("Required part is not present.",request.getRequestURI(),(long)HttpStatus.NOT_FOUND.value(), LocalDateTime.now());
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ErrorDetails> handleTimeoutException(TimeoutException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Operation timed out");
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ErrorDetails> handleUnsupportedOperationException(UnsupportedOperationException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Operation not supported");
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorDetails> handleMultipartException(MultipartException ex){
        ErrorDetails errorDetails = new ErrorDetails("Cannot upload file");
        logException(ex , request);
        return new ResponseEntity<>(errorDetails,HttpStatus.OK);
    }
    @ExceptionHandler(InvalidFormatException.class)
    public ResponseEntity<ErrorDetails> handleInvalidFormatExceptions(InvalidFormatException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Required field is not provided");
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationExceptionExceptions(AuthenticationException ex) {
        ErrorResponse errorDetails = new ErrorResponse("Authentication failed. Please check your credentials",request.getRequestURI(),(long)HttpStatus.UNAUTHORIZED.value(), LocalDateTime.now());
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDetails> handleAccessDeniedExceptions(AccessDeniedException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage());
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailableExceptions(ServiceUnavailableException ex) {
        ErrorResponse errorDetails = new ErrorResponse("Service is currently unavailable.",request.getRequestURI(),(long)HttpStatus.SERVICE_UNAVAILABLE.value(), LocalDateTime.now());
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.SERVICE_UNAVAILABLE);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleMethodArgumentNotValidExceptions(MethodArgumentNotValidException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Invalid input. Please check your data and try again");
        logException(ex, request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDetails> handleParameterException(MissingServletRequestParameterException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Required parameter is not present");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }

    @ExceptionHandler(UserIdNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleCustomException(UserIdNotFoundException ex) {
        ErrorDetails errorDetails = new ErrorDetails("User not found. Please try again.");
        logException(ex , request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(UserAlreadyPresentException.class)
    public ResponseEntity<ErrorDetails> handleCustomException(UserAlreadyPresentException ex) {
        ErrorDetails errorDetails = new ErrorDetails("user already present please login");
        logException(ex , request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ErrorDetails> handleSignatureException(SignatureException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage());
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorDetails> handleExpiredJwtException(ExpiredJwtException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage());
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(ExecutionControl.UserException.class)
    public ResponseEntity<ErrorDetails> handleUserExceptionHandler(ExecutionControl.UserException ex) {
        ErrorDetails errorDetails = new ErrorDetails("User not found. Please check the user and try again.");
        logException(ex,request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(MailSendException.class)
    public ResponseEntity<ErrorDetails> handleMailSendingException(MailSendException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage());
        logException(ex , request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorDetails> handleCustomException(CustomException ex) {
        ErrorDetails errorDetails = new ErrorDetails(ex.getMessage());
        logException(ex , request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
    @ExceptionHandler(UnrecognizedPropertyException.class)
    public ResponseEntity<ErrorDetails> handleUnrecognizedPropertyException(CustomException ex) {
        ErrorDetails errorDetails = new ErrorDetails("Unknown field: " + ex.getMessage());
        logException(ex , request);
        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
    }
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorDetails> handleAllExceptions(Exception ex) {
//        ErrorDetails errorDetails = new ErrorDetails("An unexpected error occurred");
//        logException(ex, request);
//        return new ResponseEntity<>(errorDetails, HttpStatus.OK);
//    }

    private void logException(Exception ex, HttpServletRequest request) {

        logger.error("Exception occurred {} {}: ", ex,request.getContextPath());

        ExceptionLog exceptionLog = new ExceptionLog(ex.getClass().getName(), ex.getMessage() , request.getMethod(),request.getRequestURI());
        exceptionLogs.add(exceptionLog);
    }
    public static List<ExceptionLog> getExceptionLogs() {
        return exceptionLogs;
    }
}
