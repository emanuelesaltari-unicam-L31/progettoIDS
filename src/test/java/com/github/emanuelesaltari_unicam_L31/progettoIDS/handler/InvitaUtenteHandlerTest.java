package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IInvitaUtente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.UtentePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvitaUtenteHandlerTest {

    @Mock
    private UtentePersistence utentePersistence;
    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private InvitoPersistence invitoPersistence;
    private InvitaUtenteHandler handler;
    private Utente mittente;
    private Utente destinatario;
    private Team team;
    private TeamMember leader;

    @BeforeEach
    void setUp() {
        handler = new InvitaUtenteHandler(utentePersistence, teamPersistence, invitoPersistence);

        mittente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        mittente.setId(1);
        destinatario = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        destinatario.setId(2);

        team = new Team("Team Alpha");
        team.setId(1);
        leader = new TeamMember();
        leader.setUtenteRiferito(mittente);
        leader.compila(mittente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
    }

    @Test
    void invitaUtenteValidoSalvaInvitoENotificaLeader() {
        stubInvitoValido();

        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), mittente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Invito inviato", esito.getMessaggio());
        ArgumentCaptor<Invito> captor = ArgumentCaptor.forClass(Invito.class);
        verify(invitoPersistence).salvaInvito(captor.capture());

        Invito invito = captor.getValue();
        assertEquals(team, invito.getTeam());
        assertEquals(destinatario, invito.getUtente());
        assertNotNull(invito.getData());
        assertTrue(team.getInviti().contains(invito));
        assertTrue(leader.getInvitiRicevuti().contains(invito));
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubInvitoValido();
        IInvitaUtente boundary = new IInvitaUtente(handler);

        EsitoDTO esito = boundary.invitaUtente(destinatario.getId(), mittente.getId());

        assertTrue(esito.isSuccesso());
        verify(invitoPersistence).salvaInvito(any(Invito.class));
    }

    @Test
    void destinatarioNonTrovatoNonRiceveInvito() {
        when(teamPersistence.ottieniTeamMemberByUtente(mittente.getId())).thenReturn(leader);
        when(utentePersistence.ottieniUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.invitaUtente(999, mittente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Destinatario non trovato", esito.getMessaggio());
        verifyNoInteractions(invitoPersistence);
    }

    @Test
    void destinatarioGiaInUnTeamNonRiceveInvito() {
        Team altroTeam = new Team("Team Beta");
        TeamMember membroDestinatario = new TeamMember();
        membroDestinatario.setUtenteRiferito(destinatario);
        membroDestinatario.compila(destinatario.getId(), true);
        altroTeam.aggiungiMember(membroDestinatario);
        altroTeam.impostaLeader(membroDestinatario);

        when(teamPersistence.ottieniTeamMemberByUtente(mittente.getId())).thenReturn(leader);
        when(utentePersistence.ottieniUtente(destinatario.getId())).thenReturn(destinatario);
        when(teamPersistence.ottieniTeamMemberByUtente(destinatario.getId()))
                .thenReturn(membroDestinatario);

        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), mittente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Destinatario già in un team", esito.getMessaggio());
        verify(invitoPersistence, never()).salvaInvito(any());
    }

    @Test
    void mittenteSenzaTeamNonPuoInvitare() {
        when(teamPersistence.ottieniTeamMemberByUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        verifyNoInteractions(utentePersistence, invitoPersistence);
    }

    private void stubInvitoValido() {
        when(teamPersistence.ottieniTeamMemberByUtente(mittente.getId())).thenReturn(leader);
        when(utentePersistence.ottieniUtente(destinatario.getId())).thenReturn(destinatario);
        when(teamPersistence.ottieniTeamMemberByUtente(destinatario.getId())).thenReturn(null);
    }
}
