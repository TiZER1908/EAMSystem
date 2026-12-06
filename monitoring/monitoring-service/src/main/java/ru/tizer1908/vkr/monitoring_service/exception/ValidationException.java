package ru.tizer1908.vkr.monitoring_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException{
private static final long serialVersionUID = 1L;
	
	public ValidationException(String message) {
        super(message);
        System.out.println(message);
    }
}
