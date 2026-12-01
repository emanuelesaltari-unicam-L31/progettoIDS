package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;

public interface SegnalazioneTeamPersistence {

    SegnalazioneTeam ottieniSegnalazioneTeam(int idHackathon, int idTeam);

    void salvaSegnalazione(SegnalazioneTeam segnalazioneTeam);
}
