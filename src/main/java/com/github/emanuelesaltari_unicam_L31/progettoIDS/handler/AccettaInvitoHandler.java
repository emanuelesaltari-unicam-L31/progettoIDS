package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class AccettaInvitoHandler {

    private final InvitoPersistence invitoPersistence;
    private final TeamPersistence teamPersistence;

    public AccettaInvitoHandler(InvitoPersistence invitoPersistence,
                                TeamPersistence teamPersistence) {
        this.invitoPersistence = invitoPersistence;
        this.teamPersistence = teamPersistence;
    }

    public EsitoDTO accettaInvito(int idInvito, int idUtente) {
        Invito invito = invitoPersistence.ottieniInvito(idInvito);
        if (invito == null) {
            return new EsitoDTO(false, "Invito non trovato");
        }

        if (invito.getUtente() == null || invito.getUtente().getId() != idUtente) {
            return new EsitoDTO(false, "Invito non valido per l'utente");
        }

        if (teamPersistence.ottieniTeamMemberByUtente(idUtente) != null) {
            return new EsitoDTO(false, "Non puoi partecipare a più team");
        }

        Team team = invito.getTeam();
        TeamMember member = new TeamMember();
        team.aggiungiMember(member);
        member.setUtenteRiferito(invito.getUtente());
        member.compila(idUtente, false);
        team.subscribe(member);

        invitoPersistence.delete(invito);
        team.rimuoviInvito(invito);
        teamPersistence.aggiornaTeam(team);

        return new EsitoDTO(true, "Adesione al team confermata");
    }
}
