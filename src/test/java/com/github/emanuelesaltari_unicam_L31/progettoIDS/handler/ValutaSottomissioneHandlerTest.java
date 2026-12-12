package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IValutaSottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ValutaSottomissioneHandlerTest {

    @Mock
    private SottomissionePersistence sottomissionePersistence;
    private ValutaSottomissioneHandler handler;
    private Sottomissione sottomissione;

    @BeforeEach
    void setUp() {
        handler = new ValutaSottomissioneHandler(sottomissionePersistence);

        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        Team team = new Team("Team Alpha");
        sottomissione = new Sottomissione("Progetto Alpha", team, hackathon);
        sottomissione.setId(1);

        lenient().when(sottomissionePersistence.ottieniSottomissione(sottomissione.getId()))
                .thenReturn(sottomissione);
    }

    @Test
    void valutaSottomissioneValidaRegistraPunteggioEGiudizio() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 8, "Ottimo lavoro");

        assertTrue(esito.isSuccesso());
        assertEquals("Valutazione registrata", esito.getMessaggio());
        assertEquals(8, sottomissione.getPunteggio());
        assertEquals("Ottimo lavoro", sottomissione.getGiudizio());
        assertTrue(sottomissione.isValutata());
        verify(sottomissionePersistence).aggiornaSottomissione(sottomissione);
    }

    @Test
    void punteggioNegativoNonValutaLaSottomissione() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), -1, "Buono");

        assertFalse(esito.isSuccesso());
        assertEquals("Valutazione non valida", esito.getMessaggio());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void punteggioOltreDieciNonValutaLaSottomissione() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 11, "Buono");

        assertFalse(esito.isSuccesso());
        assertEquals("Valutazione non valida", esito.getMessaggio());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void giudizioVuotoNonValutaLaSottomissione() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 7, " ");

        assertFalse(esito.isSuccesso());
        assertEquals("Valutazione non valida", esito.getMessaggio());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void giudizioNulloNonValutaLaSottomissione() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 7, null);

        assertFalse(esito.isSuccesso());
        assertEquals("Valutazione non valida", esito.getMessaggio());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void punteggioZeroEValido() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 0, "Accettabile");

        assertTrue(esito.isSuccesso());
        assertEquals(0, sottomissione.getPunteggio());
        assertEquals("Accettabile", sottomissione.getGiudizio());
        assertTrue(sottomissione.isValutata());
        verify(sottomissionePersistence).aggiornaSottomissione(sottomissione);
    }

    @Test
    void punteggioDieciEValido() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 10, "Perfetto");

        assertTrue(esito.isSuccesso());
        assertEquals(10, sottomissione.getPunteggio());
        assertEquals("Perfetto", sottomissione.getGiudizio());
        verify(sottomissionePersistence).aggiornaSottomissione(sottomissione);
    }

    @Test
    void sottomissioneGiaValutataNonVieneSovrascritta() {
        sottomissione.setPunteggio(8);
        sottomissione.setGiudizio("Ottimo lavoro");

        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId(), 9, "Nuovo giudizio");

        assertFalse(esito.isSuccesso());
        assertEquals("Valutazione già presente", esito.getMessaggio());
        assertEquals(8, sottomissione.getPunteggio());
        assertEquals("Ottimo lavoro", sottomissione.getGiudizio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void sottomissioneInesistenteRestituisceErrore() {
        EsitoDTO esito = handler.valutaSottomissione(sottomissione.getId() + 100, 8, "Ottimo lavoro");

        assertFalse(esito.isSuccesso());
        assertEquals("Sottomissione non trovata", esito.getMessaggio());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IValutaSottomissione boundary = new IValutaSottomissione(handler);

        EsitoDTO esito = boundary.valutaSottomissione(sottomissione.getId(), 6, "Buono");

        assertTrue(esito.isSuccesso());
        assertEquals(6, sottomissione.getPunteggio());
        assertEquals("Buono", sottomissione.getGiudizio());
        verify(sottomissionePersistence).aggiornaSottomissione(sottomissione);
    }
}
