package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;

import java.util.ArrayList;
import java.util.List;

public class FakeSegnalazioneTeamPersistence implements SegnalazioneTeamPersistence {

    private final List<SegnalazioneTeam> segnalazioni = new ArrayList<>();
    private int prossimoId = 1;

    @Override
    public SegnalazioneTeam ottieniSegnalazioneTeam(int idHackathon, int idTeam) {
        for (SegnalazioneTeam segnalazione : segnalazioni) {
            if (segnalazione.getHackathon() != null
                    && segnalazione.getHackathon().getId() == idHackathon
                    && segnalazione.getTeam() != null
                    && segnalazione.getTeam().getId() == idTeam) {
                return segnalazione;
            }
        }
        return null;
    }

    @Override
    public void salvaSegnalazione(SegnalazioneTeam segnalazioneTeam) {
        if (segnalazioneTeam.getId() == 0) {
            segnalazioneTeam.setId(prossimoId++);
        }
        if (!segnalazioni.contains(segnalazioneTeam)) {
            segnalazioni.add(segnalazioneTeam);
        }
    }

    public List<SegnalazioneTeam> tutti() {
        return List.copyOf(segnalazioni);
    }
}
