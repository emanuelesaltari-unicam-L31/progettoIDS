package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.ICreaTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeUtentePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreaTeamHandlerTest {

    private FakeTeamPersistence teamPersistence;
    private FakeUtentePersistence utentePersistence;
    private CreaTeamHandler handler;
    private Utente utente;

    @BeforeEach
    void setUp() {
        teamPersistence = new FakeTeamPersistence();
        utentePersistence = new FakeUtentePersistence();
        handler = new CreaTeamHandler(teamPersistence, utentePersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utentePersistence.salva(utente);
    }

    @Test
    void creaTeamValidoSalvaIlTeamEImpostaLeader() {
        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione del team", "IT60X0542811101000000123456", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Team creato", esito.getMessaggio());
        assertEquals(1, teamPersistence.tutti().size());

        Team team = teamPersistence.tutti().get(0);
        assertEquals("Team Alpha", team.getNome());
        assertEquals("Descrizione del team", team.getDescrizione());
        assertEquals("IT60X0542811101000000123456", team.getCoordinatePagamento());
        assertEquals(1, team.getMembers().size());

        TeamMember leader = team.getLeader();
        assertNotNull(leader);
        assertTrue(leader.isLeader());
        assertEquals(team, leader.getTeam());
        assertEquals(utente, leader.getUtenteRiferito());
        assertEquals(leader, teamPersistence.ottieniTeamMemberByUtente(utente.getId()));
    }

    @Test
    void utenteGiaInTeamNonCreaUnSecondoTeam() {
        handler.creaTeam("Team Alpha", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        EsitoDTO esito = handler.creaTeam(
                "Team Beta", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Utente già in un team", esito.getMessaggio());
        assertEquals(1, teamPersistence.tutti().size());
    }

    @Test
    void nomeVuotoNonCreaIlTeam() {
        EsitoDTO esito = handler.creaTeam(
                " ", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        assertTrue(teamPersistence.tutti().isEmpty());
    }

    @Test
    void descrizioneVuotaNonCreaIlTeam() {
        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", " ", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        assertTrue(teamPersistence.tutti().isEmpty());
    }

    @Test
    void coordinatePagamentoVuoteNonCreanoIlTeam() {
        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione", " ", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        assertTrue(teamPersistence.tutti().isEmpty());
    }

    @Test
    void utenteInesistenteNonCreaIlTeam() {
        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione", "IT60X0542811101000000123456", 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non trovato", esito.getMessaggio());
        assertTrue(teamPersistence.tutti().isEmpty());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        ICreaTeam boundary = new ICreaTeam(handler);

        EsitoDTO esito = boundary.creaTeam(
                "Team Alpha", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(1, teamPersistence.tutti().size());
    }
}
