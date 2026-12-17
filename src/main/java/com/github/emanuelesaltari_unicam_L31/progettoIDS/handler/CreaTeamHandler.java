package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.UtentePersistence;

@Service
@Transactional
public class CreaTeamHandler {

    private final TeamPersistence teamPersistence;
    private final UtentePersistence utentePersistence;

    public CreaTeamHandler(TeamPersistence teamPersistence, UtentePersistence utentePersistence) {
        this.teamPersistence = teamPersistence;
        this.utentePersistence = utentePersistence;
    }

    public EsitoDTO creaTeam(String nome, String descrizione,
                             String coordinatePagamento, int idUtente) {
        if (teamPersistence.ottieniTeamMemberByUtente(idUtente) != null) {
            return new EsitoDTO(false, "Utente già in un team");
        }
        if (!checkCampi(nome, descrizione, coordinatePagamento)) {
            return new EsitoDTO(false, "Campi obbligatori mancanti");
        }

        Utente utente = utentePersistence.ottieniUtente(idUtente);
        if (utente == null) {
            return new EsitoDTO(false, "Utente non trovato");
        }

        Team team = new Team(nome);
        team.setDescrizione(descrizione);
        team.setCoordinatePagamento(coordinatePagamento);

        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(utente);
        leader.compila(idUtente, true);

        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);

        teamPersistence.salvaTeam(team);
        return new EsitoDTO(true, "Team creato");
    }

    private boolean checkCampi(String nome, String descrizione, String coordinatePagamento) {
        return nome != null && !nome.isBlank()
                && descrizione != null && !descrizione.isBlank()
                && coordinatePagamento != null && !coordinatePagamento.isBlank();
    }
}
