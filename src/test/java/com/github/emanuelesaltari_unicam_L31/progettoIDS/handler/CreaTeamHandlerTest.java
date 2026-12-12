package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.ICreaTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreaTeamHandlerTest {

    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private UtentePersistence utentePersistence;
    private CreaTeamHandler handler;
    private Utente utente;

    @BeforeEach
    void setUp() {
        handler = new CreaTeamHandler(teamPersistence, utentePersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);
    }

    @Test
    void creaTeamValidoSalvaIlTeamEImpostaLeader() {
        stubUtenteSenzaTeam();

        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione del team", "IT60X0542811101000000123456", utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Team creato", esito.getMessaggio());
        ArgumentCaptor<Team> captor = ArgumentCaptor.forClass(Team.class);
        verify(teamPersistence).salvaTeam(captor.capture());

        Team team = captor.getValue();
        assertEquals("Team Alpha", team.getNome());
        assertEquals("Descrizione del team", team.getDescrizione());
        assertEquals("IT60X0542811101000000123456", team.getCoordinatePagamento());
        assertEquals(1, team.getMembers().size());

        TeamMember leader = team.getLeader();
        assertNotNull(leader);
        assertTrue(leader.isLeader());
        assertEquals(team, leader.getTeam());
        assertEquals(utente, leader.getUtenteRiferito());
    }

    @Test
    void utenteGiaInTeamNonCreaUnSecondoTeam() {
        TeamMember esistente = new TeamMember();
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId()))
                .thenReturn(null, esistente);
        when(utentePersistence.ottieniUtente(utente.getId())).thenReturn(utente);

        handler.creaTeam("Team Alpha", "Descrizione", "IT60X0542811101000000123456", utente.getId());
        EsitoDTO esito = handler.creaTeam(
                "Team Beta", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Utente già in un team", esito.getMessaggio());
        verify(teamPersistence, times(1)).salvaTeam(any(Team.class));
    }

    @Test
    void nomeVuotoNonCreaIlTeam() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);

        EsitoDTO esito = handler.creaTeam(
                " ", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        verify(teamPersistence, never()).salvaTeam(any());
        verifyNoInteractions(utentePersistence);
    }

    @Test
    void descrizioneVuotaNonCreaIlTeam() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);

        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", " ", "IT60X0542811101000000123456", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        verify(teamPersistence, never()).salvaTeam(any());
        verifyNoInteractions(utentePersistence);
    }

    @Test
    void coordinatePagamentoVuoteNonCreanoIlTeam() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);

        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione", " ", utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Campi obbligatori mancanti", esito.getMessaggio());
        verify(teamPersistence, never()).salvaTeam(any());
        verifyNoInteractions(utentePersistence);
    }

    @Test
    void utenteInesistenteNonCreaIlTeam() {
        when(teamPersistence.ottieniTeamMemberByUtente(999)).thenReturn(null);
        when(utentePersistence.ottieniUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.creaTeam(
                "Team Alpha", "Descrizione", "IT60X0542811101000000123456", 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non trovato", esito.getMessaggio());
        verify(teamPersistence, never()).salvaTeam(any());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubUtenteSenzaTeam();
        ICreaTeam boundary = new ICreaTeam(handler);

        EsitoDTO esito = boundary.creaTeam(
                "Team Alpha", "Descrizione", "IT60X0542811101000000123456", utente.getId());

        assertTrue(esito.isSuccesso());
        verify(teamPersistence).salvaTeam(any(Team.class));
    }

    private void stubUtenteSenzaTeam() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(null);
        when(utentePersistence.ottieniUtente(utente.getId())).thenReturn(utente);
    }
}
