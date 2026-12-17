package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class RimuoviTeamHandler {

    private final HackathonPersistence hackathonPersistence;
    private final TeamPersistence teamPersistence;
    private final SottomissionePersistence sottomissionePersistence;

    public RimuoviTeamHandler(HackathonPersistence hackathonPersistence,
                              TeamPersistence teamPersistence,
                              SottomissionePersistence sottomissionePersistence) {
        this.hackathonPersistence = hackathonPersistence;
        this.teamPersistence = teamPersistence;
        this.sottomissionePersistence = sottomissionePersistence;
    }

    public EsitoDTO rimuoviTeam(int idHackathon, int idTeam) {
        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        Team team = teamPersistence.ottieniTeamPartecipante(idTeam, idHackathon);

        if (hackathon == null || hackathon.getStato() == StatoHackathon.CONCLUSO) {
            return new EsitoDTO(false, "Non è più possibile compiere modifiche per questo hackathon");
        }
        if (team == null) {
            return new EsitoDTO(false, "Il team non è iscritto all'hackathon");
        }

        hackathon.rimuoviTeam(team);
        hackathon.unsubscribe(team);
        hackathonPersistence.aggiornaHackathon(hackathon);
        sottomissionePersistence.eliminaSottomissioniByTeamHackathon(idTeam, idHackathon);
        team.notifyRimozione(hackathon);

        return new EsitoDTO(true, "Team rimosso dall'hackathon");
    }
}
