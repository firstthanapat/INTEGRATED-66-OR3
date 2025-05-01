package sit.int221.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import sit.int221.backend.dtos.ErrorResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

  

//     @ExceptionHandler(ItemNotFoundException.class)
// @ResponseStatus(HttpStatus.NOT_FOUND)
// public ErrorResponse handleItemNotFound(ItemNotFoundException ex) {
//     return new ErrorResponse(ex.getMessage(), "404");
// }
    @ExceptionHandler(ItemNotFoundException.class)
@ResponseStatus(HttpStatus.NOT_FOUND)
public ErrorResponse handleItemNotFound(ItemNotFoundException ex) {
    return new ErrorResponse(
        HttpStatus.NOT_FOUND.value(),
        ex.getMessage()
    );
}
}

