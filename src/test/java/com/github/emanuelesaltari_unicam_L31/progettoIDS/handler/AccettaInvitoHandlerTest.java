package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IAccettaInvito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeInvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccettaInvitoHandlerTest {

    private FakeInvitoPersistence invitoPersistence;
    private FakeTeamPersistence teamPersistence;
    private AccettaInvitoHandler handler;
    private Utente utente;
    private Team team;
    private Invito invito;

    @BeforeEach
    void setUp() {
        invitoPersistence = new FakeInvitoPersistence();
        teamPersistence = new FakeTeamPersistence();
        handler = new AccettaInvitoHandler(invitoPersistence, teamPersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);
        Utente leaderUtente = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        leaderUtente.setId(2);

        team = new Team("Team Alpha");
        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(leaderUtente);
        leader.compila(leaderUtente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
        teamPersistence.salvaTeam(team);

        invito = new Invito();
        invito.compila(team, utente);
        invitoPersistence.salvaInvito(invito);
        team.aggiungiInvito(invito);
    }

    @Test
    void accettaInvitoValidoAggiungeIlMemberERimuoveLInvito() {
        EsitoDTO esito = handler.accettaInvito(invito.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Adesione al team confermata", esito.getMessaggio());
        assertTrue(invitoPersistence.tutti().isEmpty());
        assertTrue(team.getInviti().isEmpty());
        assertEquals(2, team.getMembers().size());

        TeamMember nuovoMember = team.getMembers().stream()
                .filter(member -> member.getUtenteRiferito() == utente)
                .findFirst()
                .orElse(null);
        assertNotNull(nuovoMember);
        assertFalse(nuovoMember.isLeader());
        assertEquals(team, nuovoMember.getTeam());
        assertEquals(1, teamPersistence.getAggiornamentiTeam());
    }

    @Test
    void invitoInesistenteNonAggiungeMember() {
        EsitoDTO esito = handler.accettaInvito(999, utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Invito non trovato", esito.getMessaggio());
        assertEquals(0, teamPersistence.getAggiornamentiTeam());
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
        teamPersistence.salvaTeam(altroTeam);

        EsitoDTO esito = handler.accettaInvito(invito.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non puoi partecipare a più team", esito.getMessaggio());
        assertEquals(1, invitoPersistence.tutti().size());
        assertTrue(team.getInviti().contains(invito));
        assertEquals(1, team.getMembers().size());
        assertEquals(0, teamPersistence.getAggiornamentiTeam());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IAccettaInvito boundary = new IAccettaInvito(handler);

        EsitoDTO esito = boundary.accettaInvito(invito.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertTrue(invitoPersistence.tutti().isEmpty());
        assertEquals(2, team.getMembers().size());
    }
}
