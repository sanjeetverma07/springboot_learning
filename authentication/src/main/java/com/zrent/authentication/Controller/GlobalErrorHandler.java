package com.zrent.authentication.Controller;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.zrent.authentication.Configuration.CustomError;
import com.zrent.authentication.DTO.ResponseBody;

@RestControllerAdvice
public class GlobalErrorHandler {
    @ExceptionHandler(CustomError.class)
    public ResponseEntity<ResponseBody> handleAllExceptions(CustomError ex) {
        ResponseBody responseBody = new ResponseBody();
        responseBody.setStatus(ex.getStatus()+"");
        responseBody.setBody(ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(responseBody);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseBody> handleAllExceptions(Exception ex) {
        ResponseBody responseBody = new ResponseBody();
        responseBody.setStatus("500");
        // responseBody.setBody("An error occurred: " + ex.getMessage());
        responseBody.setBody("Something went wrong");
        return ResponseEntity.status(HttpStatusCode.valueOf(500)).body(responseBody);
    }
}
