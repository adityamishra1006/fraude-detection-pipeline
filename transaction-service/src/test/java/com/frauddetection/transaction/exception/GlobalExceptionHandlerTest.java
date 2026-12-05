package com.frauddetection.transaction.exception;

import com.frauddetection.transaction.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnBadRequestForValidationError() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        BindingResult bindingResult = mock(BindingResult.class);
        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        FieldError fieldError = new FieldError(
                "createTransactionRequest",
                "currency",
                "Currency must be a 3-letter uppercase code"
        );

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        var response = handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ApiErrorResponse body = response.getBody();
        assertEquals(400, body.status());
        assertEquals(
                "Currency must be a 3-letter uppercase code",
                body.message()
        );
    }

    @Test
    void shouldReturnNotFoundForMissingTransaction(){
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        TransactionNotFoundException exception = new TransactionNotFoundException("Transaction not found with id: 123");

        var response = handler.handleTransactionNotFoundException(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ApiErrorResponse body = response.getBody();
        assertEquals(404, body.status());
        assertEquals("Transaction not found with id: 123", body.message());
    }
}