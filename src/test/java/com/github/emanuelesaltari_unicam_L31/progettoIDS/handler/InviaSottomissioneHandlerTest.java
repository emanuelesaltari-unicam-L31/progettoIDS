package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IInviaSottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeSottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InviaSottomissioneHandlerTest {

    private FakeHackathonPersistence hackathonPersistence;
    private FakeTeamPersistence teamPersistence;
    private FakeSottomissionePersistence sottomissionePersistence;
    private InviaSottomissioneHandler handler;
    private Hackathon hackathon;
    private Team team;
    private Utente utente;

    @BeforeEach
    void setUp() {
        hackathonPersistence = new FakeHackathonPersistence();
        teamPersistence = new FakeTeamPersistence(hackathonPersistence);
        sottomissionePersistence = new FakeSottomissionePersistence();
        handler = new InviaSottomissioneHandler(
                teamPersistence, hackathonPersistence, sottomissionePersistence);

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaInizioFine(
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        hackathonPersistence.salvaHackathon(hackathon);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);

        team = new Team("Team Alpha");
        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(utente);
        leader.compila(utente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
        teamPersistence.salvaTeam(team);

        hackathon.aggiungiTeam(team);
    }

    @Test
    void inviaSottomissioneCreaUnaNuovaSottomissione() {
        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Sottomissione salvata", esito.getMessaggio());
        assertEquals(1, sottomissionePersistence.tutti().size());

        Sottomissione sottomissione = sottomissionePersistence.tutti().get(0);
        assertEquals("Progetto Alpha", sottomissione.getDati());
        assertEquals(team, sottomissione.getTeam());
        assertEquals(hackathon, sottomissione.getHackathon());
        assertEquals(0, sottomissionePersistence.getAggiornamenti());
    }

    @Test
    void inviaSottomissioneAggiornaQuellaEsistente() {
        Sottomissione esistente = new Sottomissione("Vecchio progetto", team, hackathon);
        sottomissionePersistence.salva(esistente);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Nuovo progetto", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(1, sottomissionePersistence.tutti().size());
        assertEquals("Nuovo progetto", esistente.getDati());
        assertEquals(1, sottomissionePersistence.getAggiornamenti());
    }

    @Test
    void unTeamNonPartecipanteNonPuoInviare() {
        Team altroTeam = new Team("Team Beta");
        teamPersistence.salvaTeam(altroTeam);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), altroTeam.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invio non possibile", esito.getMessaggio());
        assertTrue(sottomissionePersistence.tutti().isEmpty());
    }

    @Test
    void laScadenzaSuperataBloccaLInvio() {
        hackathon.impostaInizioFine(
                LocalDateTime.now().minusDays(3), LocalDateTime.now().minusDays(1));

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Scadenza superata", esito.getMessaggio());
        assertTrue(sottomissionePersistence.tutti().isEmpty());
    }

    @Test
    void utenteSenzaTeamNonPuoInviare() {
        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        assertTrue(sottomissionePersistence.tutti().isEmpty());
    }

    @Test
    void hackathonInesistenteNonPermetteLInvio() {
        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId() + 100, team.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invio non possibile", esito.getMessaggio());
        assertTrue(sottomissionePersistence.tutti().isEmpty());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IInviaSottomissione boundary = new IInviaSottomissione(handler);

        EsitoDTO esito = boundary.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(1, sottomissionePersistence.tutti().size());
    }
}
