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
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeSegnalazioneTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SegnalaTeamHandlerTest {

    private FakeHackathonPersistence hackathonPersistence;
    private FakeTeamPersistence teamPersistence;
    private FakeSegnalazioneTeamPersistence segnalazioneTeamPersistence;
    private SegnalaTeamHandler handler;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        hackathonPersistence = new FakeHackathonPersistence();
        teamPersistence = new FakeTeamPersistence();
        segnalazioneTeamPersistence = new FakeSegnalazioneTeamPersistence();
        handler = new SegnalaTeamHandler(
                teamPersistence, segnalazioneTeamPersistence, hackathonPersistence);

        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        Mentore mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathonPersistence.salvaHackathon(hackathon);

        team = new Team("Team Alpha");
        teamPersistence.salva(team);
        teamPersistence.aggiungiPartecipazione(team, hackathon);
    }

    @Test
    void segnalaTeamValidoSalvaLaSegnalazione() {
        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId(), "Violazione del regolamento");

        assertTrue(esito.isSuccesso());
        assertEquals("Segnalazione registrata", esito.getMessaggio());
        assertEquals(1, segnalazioneTeamPersistence.tutti().size());

        SegnalazioneTeam segnalazione = segnalazioneTeamPersistence.tutti().get(0);
        assertEquals("Violazione del regolamento", segnalazione.getMotivazione());
        assertEquals(team, segnalazione.getTeam());
        assertEquals(hackathon, segnalazione.getHackathon());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        ISegnalaTeam boundary = new ISegnalaTeam(handler);

        EsitoDTO esito = boundary.segnalaTeam(
                hackathon.getId(), team.getId(), "Violazione del regolamento");

        assertTrue(esito.isSuccesso());
        assertEquals(1, segnalazioneTeamPersistence.tutti().size());
    }

    @Test
    void unTeamNonPartecipanteNonVieneSegnalato() {
        Team altroTeam = new Team("Team Beta");
        teamPersistence.salva(altroTeam);

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), altroTeam.getId(), "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        assertTrue(segnalazioneTeamPersistence.tutti().isEmpty());
    }

    @Test
    void motivazioneVuotaNonVieneSegnalata() {
        EsitoDTO esito = handler.segnalaTeam(hackathon.getId(), team.getId(), " ");

        assertFalse(esito.isSuccesso());
        assertEquals("Motivazione non valida", esito.getMessaggio());
        assertTrue(segnalazioneTeamPersistence.tutti().isEmpty());
    }

    @Test
    void motivazioneNullaNonVieneSegnalata() {
        EsitoDTO esito = handler.segnalaTeam(hackathon.getId(), team.getId(), null);

        assertFalse(esito.isSuccesso());
        assertEquals("Motivazione non valida", esito.getMessaggio());
        assertTrue(segnalazioneTeamPersistence.tutti().isEmpty());
    }

    @Test
    void unaSegnalazioneGiaPresenteNonVieneDuplicata() {
        handler.segnalaTeam(hackathon.getId(), team.getId(), "Prima violazione");

        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId(), "Seconda violazione");

        assertFalse(esito.isSuccesso());
        assertEquals("Segnalazione già presente", esito.getMessaggio());
        assertEquals(1, segnalazioneTeamPersistence.tutti().size());
    }

    @Test
    void unHackathonInesistenteNonVieneSegnalato() {
        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId() + 100, team.getId(), "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        assertTrue(segnalazioneTeamPersistence.tutti().isEmpty());
    }

    @Test
    void unTeamInesistenteNonVieneSegnalato() {
        EsitoDTO esito = handler.segnalaTeam(
                hackathon.getId(), team.getId() + 100, "Violazione del regolamento");

        assertFalse(esito.isSuccesso());
        assertEquals("Team non partecipa all'hackathon", esito.getMessaggio());
        assertTrue(segnalazioneTeamPersistence.tutti().isEmpty());
    }

    @Test
    void notificaGliObserverConLhackathonCorretto() {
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
}
