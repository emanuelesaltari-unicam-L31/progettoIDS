package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class ApriTicketHandler {

    private final TeamPersistence teamPersistence;
    private final HackathonPersistence hackathonPersistence;
    private final RichiestaSupportoPersistence richiestaSupportoPersistence;

    public ApriTicketHandler(TeamPersistence teamPersistence,
                             HackathonPersistence hackathonPersistence,
                             RichiestaSupportoPersistence richiestaSupportoPersistence) {
        this.teamPersistence = teamPersistence;
        this.hackathonPersistence = hackathonPersistence;
        this.richiestaSupportoPersistence = richiestaSupportoPersistence;
    }

    public EsitoDTO apriTicket(int idHackathon, String messaggio, int idUtente) {
        TeamMember teamMember = teamPersistence.ottieniTeamMemberByUtente(idUtente);
        if (teamMember == null) {
            return new EsitoDTO(false, "Utente non appartenente a un team");
        }

        Team team = teamMember.getTeam();
        if (team == null) {
            return new EsitoDTO(false, "Team non trovato");
        }

        if (!teamPersistence.isTeamPartecipante(team.getId(), idHackathon)) {
            return new EsitoDTO(false, "Team non iscritto all'hackathon");
        }

        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        if (hackathon == null || hackathon.getStato() != StatoHackathon.CORSO) {
            return new EsitoDTO(false, "Non è possibile aprire nuovi ticket");
        }

        RichiestaSupporto richiesta = new RichiestaSupporto();
        richiesta.compila(messaggio, team, hackathon, teamMember);
        richiestaSupportoPersistence.salvaRichiestaSupporto(richiesta);

        return new EsitoDTO(true, "Richiesta di supporto creata");
    }
}
