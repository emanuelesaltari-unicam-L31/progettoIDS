package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IInviaSottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InviaSottomissioneHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private SottomissionePersistence sottomissionePersistence;
    private InviaSottomissioneHandler handler;
    private Hackathon hackathon;
    private Team team;
    private Utente utente;
    private TeamMember leader;

    @BeforeEach
    void setUp() {
        handler = new InviaSottomissioneHandler(
                teamPersistence, hackathonPersistence, sottomissionePersistence);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaInizioFine(
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);

        team = new Team("Team Alpha");
        team.setId(1);
        leader = new TeamMember();
        leader.setUtenteRiferito(utente);
        leader.compila(utente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);

        hackathon.aggiungiTeam(team);
    }

    @Test
    void inviaSottomissioneCreaUnaNuovaSottomissione() {
        stubInvioValido();
        when(sottomissionePersistence.ottieniSottomissioneByTeamHackathon(
                team.getId(), hackathon.getId())).thenReturn(null);
        when(teamPersistence.ottieniTeam(team.getId())).thenReturn(team);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Sottomissione salvata", esito.getMessaggio());
        ArgumentCaptor<Sottomissione> captor = ArgumentCaptor.forClass(Sottomissione.class);
        verify(sottomissionePersistence).salvaSottomissione(captor.capture());

        Sottomissione sottomissione = captor.getValue();
        assertEquals("Progetto Alpha", sottomissione.getDati());
        assertEquals(team, sottomissione.getTeam());
        assertEquals(hackathon, sottomissione.getHackathon());
        verify(sottomissionePersistence, never()).aggiornaSottomissione(any());
    }

    @Test
    void inviaSottomissioneAggiornaQuellaEsistente() {
        stubInvioValido();
        Sottomissione esistente = new Sottomissione("Vecchio progetto", team, hackathon);
        esistente.setId(1);
        when(sottomissionePersistence.ottieniSottomissioneByTeamHackathon(
                team.getId(), hackathon.getId())).thenReturn(esistente);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Nuovo progetto", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Nuovo progetto", esistente.getDati());
        verify(sottomissionePersistence).aggiornaSottomissione(esistente);
        verify(sottomissionePersistence, never()).salvaSottomissione(any());
    }

    @Test
    void unTeamNonPartecipanteNonPuoInviare() {
        Team altroTeam = new Team("Team Beta");
        altroTeam.setId(2);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(teamPersistence.isTeamPartecipante(altroTeam.getId(), hackathon.getId()))
                .thenReturn(false);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), altroTeam.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invio non possibile", esito.getMessaggio());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void laScadenzaSuperataBloccaLInvio() {
        hackathon.impostaInizioFine(
                LocalDateTime.now().minusDays(3), LocalDateTime.now().minusDays(1));
        stubInvioValido();

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Scadenza superata", esito.getMessaggio());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void utenteSenzaTeamNonPuoInviare() {
        when(teamPersistence.ottieniTeamMemberByUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        verifyNoInteractions(hackathonPersistence, sottomissionePersistence);
    }

    @Test
    void hackathonInesistenteNonPermetteLInvio() {
        int idHackathonInesistente = hackathon.getId() + 100;
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(teamPersistence.isTeamPartecipante(team.getId(), idHackathonInesistente))
                .thenReturn(false);

        EsitoDTO esito = handler.inviaSottomissione(
                idHackathonInesistente, team.getId(), "Progetto Alpha", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invio non possibile", esito.getMessaggio());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubInvioValido();
        when(sottomissionePersistence.ottieniSottomissioneByTeamHackathon(
                team.getId(), hackathon.getId())).thenReturn(null);
        when(teamPersistence.ottieniTeam(team.getId())).thenReturn(team);
        IInviaSottomissione boundary = new IInviaSottomissione(handler);

        EsitoDTO esito = boundary.inviaSottomissione(
                hackathon.getId(), team.getId(), "Progetto Alpha", utente.getId());

        assertTrue(esito.isSuccesso());
        verify(sottomissionePersistence).salvaSottomissione(any(Sottomissione.class));
    }

    private void stubInvioValido() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(true);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
    }
}
