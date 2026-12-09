package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IInvitaUtente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeInvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeUtentePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvitaUtenteHandlerTest {

    private FakeUtentePersistence utentePersistence;
    private FakeTeamPersistence teamPersistence;
    private FakeInvitoPersistence invitoPersistence;
    private InvitaUtenteHandler handler;
    private Utente mittente;
    private Utente destinatario;
    private Team team;
    private TeamMember leader;

    @BeforeEach
    void setUp() {
        utentePersistence = new FakeUtentePersistence();
        teamPersistence = new FakeTeamPersistence();
        invitoPersistence = new FakeInvitoPersistence();
        handler = new InvitaUtenteHandler(utentePersistence, teamPersistence, invitoPersistence);

        mittente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utentePersistence.salva(mittente);
        destinatario = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        utentePersistence.salva(destinatario);

        team = new Team("Team Alpha");
        leader = new TeamMember();
        leader.setUtenteRiferito(mittente);
        leader.compila(mittente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
        teamPersistence.salvaTeam(team);
    }

    @Test
    void invitaUtenteValidoSalvaInvitoENotificaLeader() {
        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), mittente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Invito inviato", esito.getMessaggio());
        assertEquals(1, invitoPersistence.tutti().size());

        Invito invito = invitoPersistence.tutti().get(0);
        assertEquals(team, invito.getTeam());
        assertEquals(destinatario, invito.getUtente());
        assertNotNull(invito.getData());
        assertTrue(team.getInviti().contains(invito));
        assertTrue(leader.getInvitiRicevuti().contains(invito));
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IInvitaUtente boundary = new IInvitaUtente(handler);

        EsitoDTO esito = boundary.invitaUtente(destinatario.getId(), mittente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(1, invitoPersistence.tutti().size());
    }

    @Test
    void destinatarioNonTrovatoNonRiceveInvito() {
        EsitoDTO esito = handler.invitaUtente(999, mittente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Destinatario non trovato", esito.getMessaggio());
        assertTrue(invitoPersistence.tutti().isEmpty());
    }

    @Test
    void destinatarioGiaInUnTeamNonRiceveInvito() {
        Team altroTeam = new Team("Team Beta");
        TeamMember membroDestinatario = new TeamMember();
        membroDestinatario.setUtenteRiferito(destinatario);
        membroDestinatario.compila(destinatario.getId(), true);
        altroTeam.aggiungiMember(membroDestinatario);
        altroTeam.impostaLeader(membroDestinatario);
        teamPersistence.salvaTeam(altroTeam);

        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), mittente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Destinatario già in un team", esito.getMessaggio());
        assertTrue(invitoPersistence.tutti().isEmpty());
    }

    @Test
    void mittenteSenzaTeamNonPuoInvitare() {
        EsitoDTO esito = handler.invitaUtente(destinatario.getId(), 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        assertTrue(invitoPersistence.tutti().isEmpty());
    }
}
