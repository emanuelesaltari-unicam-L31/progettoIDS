package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;

public class ValutaSottomissioneHandler {

    private final SottomissionePersistence sottomissionePersistence;

    public ValutaSottomissioneHandler(SottomissionePersistence sottomissionePersistence) {
        this.sottomissionePersistence = sottomissionePersistence;
    }

    public EsitoDTO valutaSottomissione(int idSottomissione, int punteggio, String giudizio) {
        Sottomissione sottomissione = sottomissionePersistence.ottieniSottomissione(idSottomissione);
        sottomissione.setPunteggio(punteggio);
        sottomissione.setGiudizio(giudizio);
        sottomissionePersistence.aggiornaSottomissione(sottomissione);
        return new EsitoDTO(true, "Valutazione registrata");
    }
}
