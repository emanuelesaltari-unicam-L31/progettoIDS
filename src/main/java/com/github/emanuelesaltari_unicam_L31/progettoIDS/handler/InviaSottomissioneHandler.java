package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

import java.time.LocalDateTime;

@Service
@Transactional
public class InviaSottomissioneHandler {

    private final TeamPersistence teamPersistence;
    private final HackathonPersistence hackathonPersistence;
    private final SottomissionePersistence sottomissionePersistence;

    public InviaSottomissioneHandler(TeamPersistence teamPersistence,
                                     HackathonPersistence hackathonPersistence,
                                     SottomissionePersistence sottomissionePersistence) {
        this.teamPersistence = teamPersistence;
        this.hackathonPersistence = hackathonPersistence;
        this.sottomissionePersistence = sottomissionePersistence;
    }

    public EsitoDTO inviaSottomissione(int idHackathon, int idTeam, String dati, int idUtente) {
        TeamMember teamMember = teamPersistence.ottieniTeamMemberByUtente(idUtente);
        if (teamMember == null) {
            return new EsitoDTO(false, "Utente non appartenente a un team");
        }

        if (!teamPersistence.isTeamPartecipante(idTeam, idHackathon)) {
            return new EsitoDTO(false, "Invio non possibile");
        }

        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        if (hackathon == null) {
            return new EsitoDTO(false, "Hackathon non trovato");
        }

        if (hackathon.getDataFine() == null
                || hackathon.getDataFine().isBefore(LocalDateTime.now())) {
            return new EsitoDTO(false, "Scadenza superata");
        }

        Sottomissione esistente = sottomissionePersistence
                .ottieniSottomissioneByTeamHackathon(idTeam, idHackathon);
        if (esistente != null) {
            esistente.impostaDati(dati);
            sottomissionePersistence.aggiornaSottomissione(esistente);
        } else {
            Team team = teamPersistence.ottieniTeam(idTeam);
            Sottomissione nuova = new Sottomissione();
            nuova.compila(dati, team, hackathon);
            sottomissionePersistence.salvaSottomissione(nuova);
        }

        return new EsitoDTO(true, "Sottomissione salvata");
    }
}
