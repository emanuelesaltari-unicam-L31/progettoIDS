package com.github.emanuelesaltari_unicam_L31.progettoIDS.config;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void unIllegalArgumentDiventaErroreBadRequest() {
        ResponseEntity<EsitoDTO> response = handler.handleIllegalArgument(
                new IllegalArgumentException("Dati non validi"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(false, response.getBody().isSuccesso());
        assertEquals("Dati non validi", response.getBody().getMessaggio());
    }

    @Test
    void unEccezioneGenericaDiventaErroreInterno() {
        ResponseEntity<EsitoDTO> response = handler.handleGenericException(
                new RuntimeException("errore"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccesso());
        assertEquals("Errore interno del server", response.getBody().getMessaggio());
    }
}
