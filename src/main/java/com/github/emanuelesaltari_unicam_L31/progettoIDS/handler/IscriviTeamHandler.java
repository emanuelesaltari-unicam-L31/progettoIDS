package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

import java.time.LocalDateTime;

@Service
@Transactional
public class IscriviTeamHandler {

    private final TeamPersistence teamPersistence;
    private final HackathonPersistence hackathonPersistence;

    public IscriviTeamHandler(TeamPersistence teamPersistence,
                              HackathonPersistence hackathonPersistence) {
        this.teamPersistence = teamPersistence;
        this.hackathonPersistence = hackathonPersistence;
    }

    public EsitoDTO iscriviTeam(int idHackathon, int idUtente) {
        TeamMember teamMember = teamPersistence.ottieniTeamMemberByUtente(idUtente);
        if (teamMember == null) {
            return new EsitoDTO(false, "Utente non appartenente a un team");
        }
        if (!checkLeader(teamMember)) {
            return new EsitoDTO(false, "Solo il leader può iscrivere il team");
        }

        Team team = teamMember.getTeam();
        if (team == null) {
            return new EsitoDTO(false, "Team non trovato");
        }

        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        if (hackathon == null) {
            return new EsitoDTO(false, "Hackathon non trovato");
        }

        if (hackathon.getStato() != StatoHackathon.ISCRIZIONE
                || hackathon.getScadenzaIscrizioni() == null
                || hackathon.getScadenzaIscrizioni().isBefore(LocalDateTime.now())) {
            return new EsitoDTO(false, "Iscrizione non possibile");
        }

        if (teamPersistence.isTeamPartecipante(team.getId(), idHackathon)) {
            return new EsitoDTO(false, "Team già iscritto");
        }

        hackathon.aggiungiTeam(team);
        hackathonPersistence.aggiornaHackathon(hackathon);
        team.subscribe(hackathon.getOrganizzatore(), hackathon);
        team.notifyIscrizione(hackathon);

        return new EsitoDTO(true, "Team iscritto all'hackathon");
    }

    private boolean checkLeader(TeamMember teamMember) {
        return teamMember != null && teamMember.isLeader();
    }
}
