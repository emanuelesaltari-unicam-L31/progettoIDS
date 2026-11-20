package it.university.hackhub.handler;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.model.Giudice;
import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Mentore;
import it.university.hackhub.model.Organizzatore;
import it.university.hackhub.model.StatoHackathon;
import it.university.hackhub.persistence.FakeHackathonPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModificaStatoHackathonHandlerTest {

    private FakeHackathonPersistence persistence;
    private ModificaStatoHackathonHandler handler;
    private Organizzatore organizzatore;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        persistence = new FakeHackathonPersistence();
        handler = new ModificaStatoHackathonHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        Giudice giudice = new Giudice("giudice", "password");
        Mentore mentore = new Mentore("mentore", "password");

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        persistence.salvaHackathon(hackathon);
    }

    @Test
    void richiediHackathonRestituisceGliHackathonDellOrganizzatore() {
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
        assertEquals(StatoHackathon.CORSO, hackathon.getStato());
        assertEquals(1, notifiche.get());
    }

    @Test
    void nonAvanzaUnHackathonGiaConcluso() {
        hackathon.impostaStato(StatoHackathon.CONCLUSO);
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        EsitoDTO esito = handler.avanzaStato(hackathon);

        assertFalse(esito.isSuccesso());
        assertEquals(StatoHackathon.CONCLUSO, hackathon.getStato());
        assertEquals(0, notifiche.get());
    }

    @Test
    void nonAvanzaVersoConclusoSenzaVincitoreProclamato() {
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);

        EsitoDTO esito = handler.avanzaStato(hackathon);

        assertFalse(esito.isSuccesso());
        assertEquals(StatoHackathon.VALUTAZIONE, hackathon.getStato());
    }
}
