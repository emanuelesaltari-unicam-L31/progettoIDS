package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ValutaSottomissioneHandler;

@RestController
public class IValutaSottomissione {

    private final ValutaSottomissioneHandler handler;

    public IValutaSottomissione(ValutaSottomissioneHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO valutaSottomissione(int idSottomissione, int punteggio, String giudizio) {
        return handler.valutaSottomissione(idSottomissione, punteggio, giudizio);
    }
}
