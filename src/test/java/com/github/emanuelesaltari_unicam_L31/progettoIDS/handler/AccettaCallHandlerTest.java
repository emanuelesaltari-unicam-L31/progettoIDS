package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarGateway;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IAccettaCall;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccettaCallHandlerTest {

    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private RichiestaSupportoPersistence richiestaSupportoPersistence;
    @Mock
    private CalendarGateway calendarGateway;
    private AccettaCallHandler handler;
    private Utente utente;
    private Team team;
    private TeamMember leader;
    private Hackathon hackathon;
    private RichiestaSupporto richiesta;
    private Mentore mentore;

    @BeforeEach
    void setUp() {
        handler = new AccettaCallHandler(
                teamPersistence, richiestaSupportoPersistence, calendarGateway);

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

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        richiesta = new RichiestaSupporto("Serve aiuto con l'API", team, hackathon);
        richiesta.setId(1);
        richiesta.setIdCall("CALL-1");
        mentore = mock(Mentore.class);
        richiesta.setMentore(mentore);
    }

    @Test
    void accettaCallValidaConfermaRegistraENotificaIlMentore() {
        stubAccettazioneValida();
        when(calendarGateway.confermaSlot(richiesta)).thenReturn(true);

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Call accettata", esito.getMessaggio());
        assertTrue(richiesta.isCallAccettata());
        verify(richiestaSupportoPersistence).aggiornaRichiestaSupporto(richiesta);
        verify(mentore).notificaAccettazioneCall(richiesta);
    }

    @Test
    void slotNonDisponibileNonRegistraLAccettazione() {
        stubAccettazioneValida();
        when(calendarGateway.confermaSlot(richiesta)).thenReturn(false);

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Slot non disponibile", esito.getMessaggio());
        assertFalse(richiesta.isCallAccettata());
        verify(richiestaSupportoPersistence, never()).aggiornaRichiestaSupporto(any());
        verify(mentore, never()).notificaAccettazioneCall(any());
    }

    @Test
    void nessunaCallPropostaNonPermetteDiAccettare() {
        richiesta.setIdCall(null);
        stubAccettazioneValida();

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Call non accettabile", esito.getMessaggio());
        verifyNoInteractions(calendarGateway);
        verify(richiestaSupportoPersistence, never()).aggiornaRichiestaSupporto(any());
    }

    @Test
    void callGiaAccettataNonVieneAccettataDiNuovo() {
        richiesta.setCallAccettata(true);
        stubAccettazioneValida();

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Call non accettabile", esito.getMessaggio());
        verifyNoInteractions(calendarGateway);
    }

    @Test
    void teamLeaderDiUnAltroTeamNonPuoAccettareLaCall() {
        Team altroTeam = new Team("Team Beta");
        altroTeam.setId(2);
        TeamMember altroLeader = new TeamMember();
        Utente altroUtente = new Utente("Luigi", "Verdi",
                LocalDateTime.of(2001, 2, 2, 0, 0), "luigi.verdi@test.it", "password");
        altroUtente.setId(2);
        altroLeader.setUtenteRiferito(altroUtente);
        altroLeader.compila(altroUtente.getId(), true);
        altroTeam.aggiungiMember(altroLeader);
        altroTeam.impostaLeader(altroLeader);
        when(teamPersistence.ottieniTeamMemberByUtente(altroUtente.getId()))
                .thenReturn(altroLeader);
        when(richiestaSupportoPersistence.ottieniRichiestaSupporto(richiesta.getId()))
                .thenReturn(richiesta);

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), altroUtente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Call non accettabile", esito.getMessaggio());
        verifyNoInteractions(calendarGateway);
    }

    @Test
    void membroNonLeaderNonPuoAccettareLaCall() {
        TeamMember nonLeader = new TeamMember();
        nonLeader.compila(utente.getId(), false);
        nonLeader.setUtenteRiferito(utente);
        team.aggiungiMember(nonLeader);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(nonLeader);
        when(richiestaSupportoPersistence.ottieniRichiestaSupporto(richiesta.getId()))
                .thenReturn(richiesta);

        EsitoDTO esito = handler.accettaCall(richiesta.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Call non accettabile", esito.getMessaggio());
        verifyNoInteractions(calendarGateway);
    }

    @Test
    void richiestaInesistenteNonPermetteDiAccettare() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(richiestaSupportoPersistence.ottieniRichiestaSupporto(999)).thenReturn(null);

        EsitoDTO esito = handler.accettaCall(999, utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Call non accettabile", esito.getMessaggio());
        verifyNoInteractions(calendarGateway);
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubAccettazioneValida();
        when(calendarGateway.confermaSlot(richiesta)).thenReturn(true);
        IAccettaCall boundary = new IAccettaCall(handler);

        EsitoDTO esito = boundary.accettaCall(richiesta.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        verify(richiestaSupportoPersistence).aggiornaRichiestaSupporto(richiesta);
        verify(mentore).notificaAccettazioneCall(richiesta);
    }

    private void stubAccettazioneValida() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(richiestaSupportoPersistence.ottieniRichiestaSupporto(richiesta.getId()))
                .thenReturn(richiesta);
    }
}
