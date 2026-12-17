package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;

@Service
@Transactional
public class ValutaSottomissioneHandler {

    private final SottomissionePersistence sottomissionePersistence;

    public ValutaSottomissioneHandler(SottomissionePersistence sottomissionePersistence) {
        this.sottomissionePersistence = sottomissionePersistence;
    }

    public EsitoDTO valutaSottomissione(int idSottomissione, int punteggio, String giudizio) {
        Sottomissione sottomissione = sottomissionePersistence.ottieniSottomissione(idSottomissione);
        if (sottomissione == null) {
            return new EsitoDTO(false, "Sottomissione non trovata");
        }
        if (!valutazioneValida(punteggio, giudizio)) {
            return new EsitoDTO(false, "Valutazione non valida");
        }
        if (sottomissione.isValutata()) {
            return new EsitoDTO(false, "Valutazione già presente");
        }
        sottomissione.setPunteggio(punteggio);
        sottomissione.setGiudizio(giudizio);
        sottomissionePersistence.aggiornaSottomissione(sottomissione);
        return new EsitoDTO(true, "Valutazione registrata");
    }

    private boolean valutazioneValida(int punteggio, String giudizio) {
        return punteggio >= 0 && punteggio <= 10
                && giudizio != null && !giudizio.isBlank();
    }
}
