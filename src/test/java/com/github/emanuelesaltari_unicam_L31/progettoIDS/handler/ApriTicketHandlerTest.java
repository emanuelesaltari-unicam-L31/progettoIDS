package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IApriTicket;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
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
class ApriTicketHandlerTest {

    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private RichiestaSupportoPersistence richiestaSupportoPersistence;
    private ApriTicketHandler handler;
    private Utente utente;
    private Team team;
    private TeamMember teamMember;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        handler = new ApriTicketHandler(
                teamPersistence, hackathonPersistence, richiestaSupportoPersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);
        team = new Team("Team Alpha");
        team.setId(1);
        teamMember = new TeamMember();
        teamMember.setUtenteRiferito(utente);
        teamMember.compila(utente.getId(), false);
        team.aggiungiMember(teamMember);

        hackathon = new Hackathon();
        hackathon.setId(2);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
    }

    @Test
    void apriTicketValidoCreaLaRichiestaSupporto() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(teamMember);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId())).thenReturn(true);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);

        EsitoDTO esito = handler.apriTicket(
                hackathon.getId(), "Serve aiuto con l'API", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Richiesta di supporto creata", esito.getMessaggio());
        ArgumentCaptor<RichiestaSupporto> captor = ArgumentCaptor.forClass(RichiestaSupporto.class);
        verify(richiestaSupportoPersistence).salvaRichiestaSupporto(captor.capture());
        RichiestaSupporto richiesta = captor.getValue();
        assertEquals("Serve aiuto con l'API", richiesta.getMessaggio());
        assertEquals(team, richiesta.getTeam());
        assertEquals(hackathon, richiesta.getHackathon());
        assertEquals(teamMember, richiesta.getMittente());
    }

    @Test
    void teamNonIscrittoNonPuoAprireUnTicket() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(teamMember);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId())).thenReturn(false);

        EsitoDTO esito = handler.apriTicket(
                hackathon.getId(), "Serve aiuto con l'API", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Team non iscritto all'hackathon", esito.getMessaggio());
        verify(richiestaSupportoPersistence, never()).salvaRichiestaSupporto(any());
        verifyNoInteractions(hackathonPersistence);
    }

    @Test
    void hackathonNonInCorsoNonPermetteDiAprireTicket() {
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(teamMember);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId())).thenReturn(true);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);

        EsitoDTO esito = handler.apriTicket(
                hackathon.getId(), "Serve aiuto con l'API", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non è possibile aprire nuovi ticket", esito.getMessaggio());
        verify(richiestaSupportoPersistence, never()).salvaRichiestaSupporto(any());
    }

    @Test
    void hackathonInesistenteNonPermetteDiAprireTicket() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(teamMember);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId())).thenReturn(true);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(null);

        EsitoDTO esito = handler.apriTicket(
                hackathon.getId(), "Serve aiuto con l'API", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non è possibile aprire nuovi ticket", esito.getMessaggio());
        verify(richiestaSupportoPersistence, never()).salvaRichiestaSupporto(any());
    }

    @Test
    void utenteSenzaTeamNonPuoAprireUnTicket() {
        when(teamPersistence.ottieniTeamMemberByUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.apriTicket(hackathon.getId(), "Serve aiuto", 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        verifyNoInteractions(hackathonPersistence, richiestaSupportoPersistence);
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(teamMember);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId())).thenReturn(true);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        IApriTicket boundary = new IApriTicket(handler);

        EsitoDTO esito = boundary.apriTicket(
                hackathon.getId(), "Serve aiuto con l'API", utente.getId());

        assertTrue(esito.isSuccesso());
        verify(richiestaSupportoPersistence).salvaRichiestaSupporto(any(RichiestaSupporto.class));
    }
}
