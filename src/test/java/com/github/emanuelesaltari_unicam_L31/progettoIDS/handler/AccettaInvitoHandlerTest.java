package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IAccettaInvito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class AccettaInvitoHandlerTest {

    @Mock
    private InvitoPersistence invitoPersistence;
    @Mock
    private TeamPersistence teamPersistence;
    private AccettaInvitoHandler handler;
    private Utente utente;
    private Team team;
    private Invito invito;

    @BeforeEach
    void setUp() {
        handler = new AccettaInvitoHandler(invitoPersistence, teamPersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);
        Utente leaderUtente = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        leaderUtente.setId(2);

        team = new Team("Team Alpha");
        team.setId(1);
        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(leaderUtente);
        leader.compila(leaderUtente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);

        invito = new Invito();
        invito.compila(team, utente);
        invito.setId(1);
        team.aggiungiInvito(invito);
    }

    @Test
    void accettaInvitoValidoAggiungeIlMemberERimuoveLInvito() {
        when(invitoPersistence.ottieniInvito(invito.getId())).thenReturn(invito);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);

        EsitoDTO esito = handler.accettaInvito(invito.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Adesione al team confermata", esito.getMessaggio());
        verify(invitoPersistence).delete(invito);
        assertTrue(team.getInviti().isEmpty());
        assertEquals(2, team.getMembers().size());

        TeamMember nuovoMember = team.getMembers().stream()
                .filter(member -> member.getUtenteRiferito() == utente)
                .findFirst()
                .orElse(null);
        assertNotNull(nuovoMember);
        assertFalse(nuovoMember.isLeader());
        assertEquals(team, nuovoMember.getTeam());
        verify(teamPersistence).aggiornaTeam(team);
    }

    @Test
    void invitoInesistenteNonAggiungeMember() {
        when(invitoPersistence.ottieniInvito(999)).thenReturn(null);

        EsitoDTO esito = handler.accettaInvito(999, utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invito non trovato", esito.getMessaggio());
        verifyNoInteractions(teamPersistence);
        assertEquals(1, team.getMembers().size());
    }

    @Test
    void invitoDiUnAltroUtenteNonAggiungeMember() {
        when(invitoPersistence.ottieniInvito(invito.getId())).thenReturn(invito);

        EsitoDTO esito = handler.accettaInvito(invito.getId(), 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Invito non valido per l'utente", esito.getMessaggio());
        verifyNoInteractions(teamPersistence);
        verify(invitoPersistence, never()).delete(any());
        assertTrue(team.getInviti().contains(invito));
        assertEquals(1, team.getMembers().size());
    }

    @Test
    void utenteGiaInUnTeamNonPuoAccettare() {
        Team altroTeam = new Team("Team Beta");
        TeamMember membroEsistente = new TeamMember();
        membroEsistente.setUtenteRiferito(utente);
        membroEsistente.compila(utente.getId(), true);
        altroTeam.aggiungiMember(membroEsistente);
        altroTeam.impostaLeader(membroEsistente);
        when(invitoPersistence.ottieniInvito(invito.getId())).thenReturn(invito);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId()))
                .thenReturn(membroEsistente);

        EsitoDTO esito = handler.accettaInvito(invito.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non puoi partecipare a più team", esito.getMessaggio());
        verify(invitoPersistence, never()).delete(any());
        assertTrue(team.getInviti().contains(invito));
        assertEquals(1, team.getMembers().size());
        verify(teamPersistence, never()).aggiornaTeam(any());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        when(invitoPersistence.ottieniInvito(invito.getId())).thenReturn(invito);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);
        IAccettaInvito boundary = new IAccettaInvito(handler);

        EsitoDTO esito = boundary.accettaInvito(invito.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        verify(invitoPersistence).delete(invito);
        assertEquals(2, team.getMembers().size());
        verify(teamPersistence).aggiornaTeam(team);
    }
}
