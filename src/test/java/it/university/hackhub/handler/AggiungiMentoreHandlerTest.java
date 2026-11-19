package it.university.hackhub.handler;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.dto.MentoreDTO;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class AggiungiMentoreHandlerTest {

    private FakeHackathonPersistence persistence;
    private AggiungiMentoreHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentoreEsistente;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        persistence = new FakeHackathonPersistence();
        handler = new AggiungiMentoreHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentoreEsistente = new Mentore("mentore-esistente", "password");

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentoreEsistente));
        persistence.salvaHackathon(hackathon);
    }

    @Test
    void richiediHackathonRestituisceSoloQuelliDellOrganizzatore() {
        Organizzatore altroOrganizzatore = new Organizzatore("altro", "password");
        Hackathon altroHackathon = new Hackathon();
        altroHackathon.impostaNome("Altro Hackathon");
        altroHackathon.impostaStato(StatoHackathon.CORSO);
        altroHackathon.impostaStaff(altroOrganizzatore, giudice, List.of(mentoreEsistente));
        persistence.salvaHackathon(altroHackathon);

        List<HackathonDTO> risultato = handler.richiediHackathon(organizzatore);

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
        assertEquals(StatoHackathon.ISCRIZIONE, risultato.get(0).getStato());
    }

    @Test
    void selezionaHackathonRestituisceIMentori() {
        List<MentoreDTO> mentori = handler.selezionaHackathon(hackathon);

        assertEquals(1, mentori.size());
        assertEquals("mentore-esistente", mentori.get(0).getUsername());
    }

    @Test
    void aggiungiMentoreValidoLoAssegnaAllHackathon() {
        handler.selezionaHackathon(hackathon);
        Mentore nuovoMentore = new Mentore("nuovo-mentore", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nuovoMentore));

        assertTrue(esito.isSuccesso());
        assertTrue(hackathon.getMentori().contains(nuovoMentore));
        assertTrue(nuovoMentore.getHackathon().contains(hackathon));
    }

    @Test
    void rifiutaMentoreGiaPresenteNellHackathon() {
        handler.selezionaHackathon(hackathon);

        EsitoDTO esito = handler.aggiungiMentore(List.of(mentoreEsistente));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void rifiutaMentoreDuplicatoNellaSelezione() {
        handler.selezionaHackathon(hackathon);
        Mentore nuovoMentore = new Mentore("nuovo-mentore", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nuovoMentore, nuovoMentore));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void rifiutaAggiuntaSenzaHackathonSelezionato() {
        Mentore nuovoMentore = new Mentore("nuovo-mentore", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nuovoMentore));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void rifiutaMentoreNonValido() {
        handler.selezionaHackathon(hackathon);
        Mentore nonValido = new Mentore(" ", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nonValido));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void notificaGliObserverDopoLAggiunta() {
        handler.selezionaHackathon(hackathon);
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        handler.aggiungiMentore(List.of(new Mentore("nuovo-mentore", "password")));

        assertEquals(1, notifiche.get());
    }
}
