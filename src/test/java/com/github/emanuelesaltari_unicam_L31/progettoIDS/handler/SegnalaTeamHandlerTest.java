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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
