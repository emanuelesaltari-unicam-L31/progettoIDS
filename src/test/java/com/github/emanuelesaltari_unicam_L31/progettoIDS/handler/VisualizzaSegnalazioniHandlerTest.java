package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IVisualizzaSegnalazioni;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SegnalazioneTeamDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizzaSegnalazioniHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private SegnalazioneTeamPersistence segnalazioneTeamPersistence;
    private VisualizzaSegnalazioniHandler handler;
    private Organizzatore organizzatore;
    private Hackathon hackathon;
    private Team team;
    private SegnalazioneTeam segnalazione;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaSegnalazioniHandler(
                hackathonPersistence, segnalazioneTeamPersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        hackathon = new Hackathon();
        hackathon.setId(2);
        hackathon.impostaNome("Hackathon Universitario");
        team = new Team("Team Alpha");
        team.setId(3);

        segnalazione = new SegnalazioneTeam(team, hackathon);
        segnalazione.setId(10);
        segnalazione.compilaSegnalazione(hackathon.getId(), team.getId(), "Violazione");
    }

    @Test
    void visualizzaLeSegnalazioniDellHackathon() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId()))
                .thenReturn(organizzatore);
        when(segnalazioneTeamPersistence.ottieniSegnalazioni(hackathon.getId()))
                .thenReturn(List.of(segnalazione));

        List<SegnalazioneTeamDTO> risultato = handler.visualizzaSegnalazioni(
                hackathon.getId(), organizzatore.getId());

        assertEquals(1, risultato.size());
        SegnalazioneTeamDTO dto = risultato.get(0);
        assertEquals(10, dto.getId());
        assertEquals("Violazione", dto.getMotivazione());
        assertEquals("Team Alpha", dto.getTeamNome());
        assertEquals("Hackathon Universitario", dto.getHackathonNome());
        verify(segnalazioneTeamPersistence).ottieniSegnalazioni(hackathon.getId());
    }

    @Test
    void organizzatoreNonCorrispondenteNonVisualizzaLeSegnalazioni() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId()))
                .thenReturn(organizzatore);

        List<SegnalazioneTeamDTO> risultato = handler.visualizzaSegnalazioni(
                hackathon.getId(), 999);

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(segnalazioneTeamPersistence);
    }

    @Test
    void hackathonInesistenteNonEsponeSegnalazioni() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId())).thenReturn(null);

        List<SegnalazioneTeamDTO> risultato = handler.visualizzaSegnalazioni(
                hackathon.getId(), organizzatore.getId());

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(segnalazioneTeamPersistence);
    }

    @Test
    void listaVuotaRestituisceElencoVuoto() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId()))
                .thenReturn(organizzatore);
        when(segnalazioneTeamPersistence.ottieniSegnalazioni(hackathon.getId()))
                .thenReturn(List.of());

        assertTrue(handler.visualizzaSegnalazioni(
                hackathon.getId(), organizzatore.getId()).isEmpty());
    }

    @Test
    void listaNullRestituisceElencoVuoto() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId()))
                .thenReturn(organizzatore);
        when(segnalazioneTeamPersistence.ottieniSegnalazioni(hackathon.getId()))
                .thenReturn(null);

        assertTrue(handler.visualizzaSegnalazioni(
                hackathon.getId(), organizzatore.getId()).isEmpty());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        when(hackathonPersistence.ottieniOrganizzatore(hackathon.getId()))
                .thenReturn(organizzatore);
        when(segnalazioneTeamPersistence.ottieniSegnalazioni(hackathon.getId()))
                .thenReturn(List.of(segnalazione));
        IVisualizzaSegnalazioni boundary = new IVisualizzaSegnalazioni(handler);

        List<SegnalazioneTeamDTO> risultato = boundary.visualizzaSegnalazioni(
                hackathon.getId(), organizzatore.getId());

        assertEquals(1, risultato.size());
        assertEquals("Violazione", risultato.get(0).getMotivazione());
    }
}
