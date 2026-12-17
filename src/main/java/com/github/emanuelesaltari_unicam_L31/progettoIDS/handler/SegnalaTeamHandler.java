package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class SegnalaTeamHandler {

    private final TeamPersistence teamPersistence;
    private final SegnalazioneTeamPersistence segnalazioneTeamPersistence;
    private final HackathonPersistence hackathonPersistence;

    public SegnalaTeamHandler(TeamPersistence teamPersistence,
                              SegnalazioneTeamPersistence segnalazioneTeamPersistence,
                              HackathonPersistence hackathonPersistence) {
        this.teamPersistence = teamPersistence;
        this.segnalazioneTeamPersistence = segnalazioneTeamPersistence;
        this.hackathonPersistence = hackathonPersistence;
    }

    public EsitoDTO segnalaTeam(int idHackathon, int idTeam, String motivazione) {
        if (motivazione == null || motivazione.isBlank()) {
            return new EsitoDTO(false, "Motivazione non valida");
        }
        Team team = teamPersistence.ottieniTeamPartecipante(idTeam, idHackathon);
        if (team == null) {
            return new EsitoDTO(false, "Team non partecipa all'hackathon");
        }

        if (segnalazioneTeamPersistence.ottieniSegnalazioneTeam(idHackathon, idTeam) != null) {
            return new EsitoDTO(false, "Segnalazione già presente");
        }

        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        if (hackathon == null) {
            return new EsitoDTO(false, "Hackathon non trovato");
        }

        SegnalazioneTeam segnalazione = new SegnalazioneTeam(team, hackathon);
        segnalazione.compilaSegnalazione(idHackathon, idTeam, motivazione);
        segnalazioneTeamPersistence.salvaSegnalazione(segnalazione);
        team.notifySegnalazione(hackathon);

        return new EsitoDTO(true, "Segnalazione registrata");
    }
}
