package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.ISegnalaTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SegnalaTeamHandlerTest {

    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private SegnalazioneTeamPersistence segnalazioneTeamPersistence;
    @Mock
    private HackathonPersistence hackathonPersistence;
    private SegnalaTeamHandler handler;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        handler = new SegnalaTeamHandler(
                teamPersistence, segnalazioneTeamPersistence, hackathonPersistence);

        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        Mentore mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));

        team = new Team("Team Alpha");
        team.setId(1);
    }

    @Test
    void segnalaTeamValidoSalvaLaSegnalazione() {
        stubSegnalazioneValida();

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId(), "Violazione del regolamento");

        assertTrue(esito.isSuccesso());
        assertEquals("Segnalazione registrata", esito.getMessaggio());
        ArgumentCaptor<SegnalazioneTeam> captor = ArgumentCaptor.forClass(SegnalazioneTeam.class);
        verify(segnalazioneTeamPersistence).salvaSegnalazione(captor.capture());

        SegnalazioneTeam segnalazione = captor.getValue();
        assertEquals("Violazione del regolamento", segnalazione.getMotivazione());
        assertEquals(team, segnalazione.getTeam());
        assertEquals(hackathon, segnalazione.getHackathon());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubSegnalazioneValida();
        ISegnalaTeam boundary = new ISegnalaTeam(handler);

        EsitoDTO esito = boundary.segnalaTeam(
                hackathon.getId(), team.getId(), "Violazione del regolamento");

        assertTrue(esito.isSuccesso());
        verify(segnalazioneTeamPersistence).salvaSegnalazione(any(SegnalazioneTeam.class));
    }

    @Test
    void unTeamNonPartecipanteNonVieneSegnalato() {
        Team altroTeam = new Team("Team Beta");
        altroTeam.setId(2);
        when(teamPersistence.ottieniTeamPartecipante(altroTeam.getId(), hackathon.getId()))
                .thenReturn(null);

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), altroTeam.getId(), "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        verify(segnalazioneTeamPersistence, never()).salvaSegnalazione(any());
    }

    @Test
    void motivazioneVuotaNonVieneSegnalata() {
        EsitoDTO esito = handler.segnalaTeam(hackathon.getId(), team.getId(), " ");

        assertFalse(esito.isSuccesso());
        assertEquals("Motivazione non valida", esito.getMessaggio());
        verifyNoInteractions(teamPersistence, segnalazioneTeamPersistence, hackathonPersistence);
    }

    @Test
    void motivazioneNullaNonVieneSegnalata() {
        EsitoDTO esito = handler.segnalaTeam(hackathon.getId(), team.getId(), null);

        assertFalse(esito.isSuccesso());
        assertEquals("Motivazione non valida", esito.getMessaggio());
        verifyNoInteractions(teamPersistence, segnalazioneTeamPersistence, hackathonPersistence);
    }

    @Test
    void unaSegnalazioneGiaPresenteNonVieneDuplicata() {
        SegnalazioneTeam esistente = new SegnalazioneTeam(team, hackathon);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);
        when(segnalazioneTeamPersistence.ottieniSegnalazioneTeam(
                hackathon.getId(), team.getId())).thenReturn(esistente);

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId(), "Seconda violazione");

        assertFalse(esito.isSuccesso());
        assertEquals("Segnalazione già presente", esito.getMessaggio());
        verify(segnalazioneTeamPersistence, never()).salvaSegnalazione(any());
        verifyNoInteractions(hackathonPersistence);
    }

    @Test
    void unHackathonInesistenteNonVieneSegnalato() {
        int idHackathonInesistente = hackathon.getId() + 100;
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), idHackathonInesistente))
                .thenReturn(null);

        EsitoDTO esito = handler.segnalaTeam(
                idHackathonInesistente, team.getId(), "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        verify(segnalazioneTeamPersistence, never()).salvaSegnalazione(any());
    }

    @Test
    void unTeamInesistenteNonVieneSegnalato() {
        int idTeamInesistente = team.getId() + 100;
        when(teamPersistence.ottieniTeamPartecipante(idTeamInesistente, hackathon.getId()))
                .thenReturn(null);

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), idTeamInesistente, "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        verify(segnalazioneTeamPersistence, never()).salvaSegnalazione(any());
    }

    @Test
    void notificaGliObserverConLhackathonCorretto() {
        stubSegnalazioneValida();
        AtomicInteger notifiche = new AtomicInteger();
        AtomicReference<Hackathon> contesto = new AtomicReference<>();
        team.subscribe(contestoHackathon -> {
            notifiche.incrementAndGet();
            contesto.set(contestoHackathon);
        }, hackathon);

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId(), "Violazione del regolamento");

        assertTrue(esito.isSuccesso());
        assertEquals(1, notifiche.get());
        assertEquals(hackathon, contesto.get());
    }

    private void stubSegnalazioneValida() {
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);
        when(segnalazioneTeamPersistence.ottieniSegnalazioneTeam(
                hackathon.getId(), team.getId())).thenReturn(null);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
    }
}
