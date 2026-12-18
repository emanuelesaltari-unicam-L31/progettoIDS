package com.github.emanuelesaltari_unicam_L31.progettoIDS.config;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<EsitoDTO> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest()
                .body(new EsitoDTO(false, exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<EsitoDTO> handleGenericException(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new EsitoDTO(false, "Errore interno del server"));
    }
}
