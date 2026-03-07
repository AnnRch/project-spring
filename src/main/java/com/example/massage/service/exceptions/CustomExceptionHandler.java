package com.example.massage.service.exceptions;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class CustomExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleSecurityException(Exception exception){

        ProblemDetail errorDetail = null;

        System.out.println("exception -> " + exception.getClass() + ", " + exception.getCause());

        if(exception instanceof BadCredentialsException){
           errorDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatusCode.valueOf(401), exception.getMessage());
            errorDetail.setProperty("access_denied_reason","Authentication Failure");
        }

        if (exception instanceof AccessDeniedException){
            errorDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatusCode.valueOf(403),
                    exception.getMessage());
            errorDetail.setProperty("access_denied_reason","not_authorized");
        }

        if (exception instanceof SignatureException){
            System.out.println("SignatureException");
            errorDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatusCode.valueOf(401),
                    exception.getMessage());
            errorDetail.setProperty("access_denied_reason","JWT signature not valid");
        }

        if (exception instanceof ExpiredJwtException){
            errorDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatusCode.valueOf(403),
                    exception.getMessage());
            errorDetail.setProperty("access_denied_reason","token has already expired");
        }


//        if(exception instanceof NoSuchElementException){
//            errorDetail = ProblemDetail.forStatusAndDetail(
//                    HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
//                    exception.getMessage());
//            errorDetail.setProperty("element_not_found_reason","element was not found");
//        }


        if (errorDetail == null) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(500), exception.getMessage());
            errorDetail.setProperty("description", "Unknown internal server error.");
        }


        return errorDetail;
    }
}
