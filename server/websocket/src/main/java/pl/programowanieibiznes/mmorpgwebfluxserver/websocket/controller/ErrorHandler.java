package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application.GameException;

@ControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(GameException.class)
    public ResponseEntity<ErrorDto> handleGameException(GameException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorDto(ex.getError()));
    }
}
