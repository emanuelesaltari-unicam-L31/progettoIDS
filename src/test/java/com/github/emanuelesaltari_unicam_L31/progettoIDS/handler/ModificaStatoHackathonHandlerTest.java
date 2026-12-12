package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModificaStatoHackathonHandlerTest {

    @Mock
    private HackathonPersistence persistence;
    private ModificaStatoHackathonHandler handler;
    private Organizzatore organizzatore;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        handler = new ModificaStatoHackathonHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        Giudice giudice = new Giudice("giudice", "password");
        Mentore mentore = new Mentore("mentore", "password");

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
    }

    @Test
    void richiediHackathonRestituisceGliHackathonDellOrganizzatore() {
        when(persistence.ottieniHackathon(organizzatore)).thenReturn(List.of(hackathon));

        List<HackathonDTO> risultato = handler.richiediHackathon(organizzatore);

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
        assertEquals(StatoHackathon.ISCRIZIONE, risultato.get(0).getStato());
    }

    @Test
    void modificaStatoRestituisceLoStatoSuccessivo() {
        assertEquals(StatoHackathon.CORSO, handler.modificaStato(hackathon));
    }

    @Test
    void modificaStatoDiUnHackathonConclusoRestituisceNull() {
        hackathon.impostaStato(StatoHackathon.CONCLUSO);

        assertNull(handler.modificaStato(hackathon));
    }

    @Test
    void avanzaStatoAggiornaLoStatoENotificaGliObserver() {
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        EsitoDTO esito = handler.avanzaStato(hackathon);

        assertTrue(esito.isSuccesso());
        assertEquals("Stato dell'hackathon aggiornato", esito.getMessaggio());
        assertEquals(StatoHackathon.CORSO, hackathon.getStato());
        assertEquals(1, notifiche.get());
        verify(persistence).aggiornaHackathon(hackathon);
    }

    @Test
    void nonAvanzaUnHackathonGiaConcluso() {
        hackathon.impostaStato(StatoHackathon.CONCLUSO);
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        EsitoDTO esito = handler.avanzaStato(hackathon);

        assertFalse(esito.isSuccesso());
        assertEquals("Hackathon già concluso", esito.getMessaggio());
        assertEquals(StatoHackathon.CONCLUSO, hackathon.getStato());
        assertEquals(0, notifiche.get());
        verify(persistence, never()).aggiornaHackathon(any());
    }

    @Test
    void nonAvanzaVersoConclusoSenzaVincitoreProclamato() {
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);

        EsitoDTO esito = handler.avanzaStato(hackathon);

        assertFalse(esito.isSuccesso());
        assertEquals("Team vincitore non proclamato", esito.getMessaggio());
        assertEquals(StatoHackathon.VALUTAZIONE, hackathon.getStato());
    }

    @Test
    void nonAvanzaUnHackathonSenzaStato() {
        Hackathon senzaStato = new Hackathon();

        EsitoDTO esito = handler.avanzaStato(senzaStato);

        assertFalse(esito.isSuccesso());
        assertEquals("Stato dell'hackathon non avanzabile", esito.getMessaggio());
        assertNull(senzaStato.getStato());
    }

    @Test
    void nonAvanzaUnHackathonNullo() {
        EsitoDTO esito = handler.avanzaStato(null);

        assertFalse(esito.isSuccesso());
        assertEquals("Hackathon non valido", esito.getMessaggio());
    }
}
