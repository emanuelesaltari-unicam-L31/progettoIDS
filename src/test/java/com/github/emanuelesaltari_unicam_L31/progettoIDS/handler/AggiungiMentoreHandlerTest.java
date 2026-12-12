package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.MentoreDTO;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AggiungiMentoreHandlerTest {

    @Mock
    private HackathonPersistence persistence;
    private AggiungiMentoreHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentoreEsistente;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        handler = new AggiungiMentoreHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentoreEsistente = new Mentore("mentore-esistente", "password");

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentoreEsistente));
    }

    @Test
    void richiediHackathonRestituisceSoloQuelliDellOrganizzatore() {
        when(persistence.ottieniHackathon(organizzatore)).thenReturn(List.of(hackathon));

        List<HackathonDTO> risultato = handler.richiediHackathon(organizzatore);

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
        assertEquals(StatoHackathon.ISCRIZIONE, risultato.get(0).getStato());
    }

    @Test
    void selezionaHackathonRestituisceIMentori() {
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);

        List<MentoreDTO> mentori = handler.selezionaHackathon(hackathon);

        assertEquals(1, mentori.size());
        assertEquals("mentore-esistente", mentori.get(0).getUsername());
    }

    @Test
    void aggiungiMentoreValidoLoAssegnaAllHackathon() {
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        handler.selezionaHackathon(hackathon);
        Mentore nuovoMentore = new Mentore("nuovo-mentore", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nuovoMentore));

        assertTrue(esito.isSuccesso());
        assertTrue(hackathon.getMentori().contains(nuovoMentore));
        assertTrue(nuovoMentore.getHackathon().contains(hackathon));
        verify(persistence).aggiornaHackathon(hackathon);
    }

    @Test
    void rifiutaMentoreGiaPresenteNellHackathon() {
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        handler.selezionaHackathon(hackathon);

        EsitoDTO esito = handler.aggiungiMentore(List.of(mentoreEsistente));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void rifiutaMentoreDuplicatoNellaSelezione() {
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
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
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        handler.selezionaHackathon(hackathon);
        Mentore nonValido = new Mentore(" ", "password");

        EsitoDTO esito = handler.aggiungiMentore(List.of(nonValido));

        assertFalse(esito.isSuccesso());
        assertEquals(1, hackathon.getMentori().size());
    }

    @Test
    void notificaGliObserverDopoLAggiunta() {
        when(persistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        handler.selezionaHackathon(hackathon);
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        handler.aggiungiMentore(List.of(new Mentore("nuovo-mentore", "password")));

        assertEquals(1, notifiche.get());
    }
}
