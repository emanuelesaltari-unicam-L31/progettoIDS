package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeSottomissionePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValutaSottomissioneHandlerTest {

    private FakeSottomissionePersistence sottomissionePersistence;
    private ValutaSottomissioneHandler handler;
    private Sottomissione sottomissione;

    @BeforeEach
    void setUp() {
        sottomissionePersistence = new FakeSottomissionePersistence();
        handler = new ValutaSottomissioneHandler(sottomissionePersistence);

        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        Team team = new Team("Team Alpha");
        sottomissione = new Sottomissione("Progetto Alpha", team, hackathon);
        sottomissionePersistence.salva(sottomissione);
    }

    @Test
    void valutaSottomissioneValidaRegistraPunteggioEGiudizio() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 8, "Ottimo lavoro");

        assertTrue(esito.isSuccesso());
        assertEquals("Valutazione registrata", esito.getMessaggio());
        assertEquals(8, sottomissione.getPunteggio());
        assertEquals("Ottimo lavoro", sottomissione.getGiudizio());
        assertTrue(sottomissione.isValutata());
    }
}
