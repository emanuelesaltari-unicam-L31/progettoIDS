package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SegnalazioneTeamDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VisualizzaSegnalazioniHandler {

    private final HackathonPersistence hackathonPersistence;
    private final SegnalazioneTeamPersistence segnalazioneTeamPersistence;

    public VisualizzaSegnalazioniHandler(HackathonPersistence hackathonPersistence,
                                         SegnalazioneTeamPersistence segnalazioneTeamPersistence) {
        this.hackathonPersistence = hackathonPersistence;
        this.segnalazioneTeamPersistence = segnalazioneTeamPersistence;
    }

    public List<SegnalazioneTeamDTO> visualizzaSegnalazioni(int idHackathon, int idOrganizzatore) {
        Organizzatore organizzatore = hackathonPersistence.ottieniOrganizzatore(idHackathon);
        if (organizzatore == null || organizzatore.getId() != idOrganizzatore) {
            return List.of();
        }

        List<SegnalazioneTeam> segnalazioni = segnalazioneTeamPersistence
                .ottieniSegnalazioni(idHackathon);
        if (segnalazioni == null || segnalazioni.isEmpty()) {
            return List.of();
        }

        List<SegnalazioneTeamDTO> risultato = new ArrayList<>();
        for (SegnalazioneTeam segnalazione : segnalazioni) {
            String teamNome = segnalazione.getTeam() == null
                    ? null
                    : segnalazione.getTeam().getNome();
            String hackathonNome = segnalazione.getHackathon() == null
                    ? null
                    : segnalazione.getHackathon().getNome();
            risultato.add(new SegnalazioneTeamDTO(
                    segnalazione.getId(),
                    segnalazione.getMotivazione(),
                    teamNome,
                    hackathonNome));
        }
        return risultato;
    }
}
