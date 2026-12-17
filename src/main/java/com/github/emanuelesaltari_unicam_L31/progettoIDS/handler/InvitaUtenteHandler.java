package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.UtentePersistence;

@Service
@Transactional
public class InvitaUtenteHandler {

    private final UtentePersistence utentePersistence;
    private final TeamPersistence teamPersistence;
    private final InvitoPersistence invitoPersistence;

    public InvitaUtenteHandler(UtentePersistence utentePersistence,
                               TeamPersistence teamPersistence,
                               InvitoPersistence invitoPersistence) {
        this.utentePersistence = utentePersistence;
        this.teamPersistence = teamPersistence;
        this.invitoPersistence = invitoPersistence;
    }

    public EsitoDTO invitaUtente(int idUtenteDestinatario, int idUtente) {
        TeamMember mittente = teamPersistence.ottieniTeamMemberByUtente(idUtente);
        if (mittente == null) {
            return new EsitoDTO(false, "Utente non appartenente a un team");
        }

        Utente destinatario = utentePersistence.ottieniUtente(idUtenteDestinatario);
        if (destinatario == null) {
            return new EsitoDTO(false, "Destinatario non trovato");
        }

        if (teamPersistence.ottieniTeamMemberByUtente(idUtenteDestinatario) != null) {
            return new EsitoDTO(false, "Destinatario già in un team");
        }

        Team team = mittente.getTeam();
        if (team == null) {
            return new EsitoDTO(false, "Team non trovato");
        }

        Invito invito = new Invito();
        invito.compila(team, destinatario);
        invitoPersistence.salvaInvito(invito);
        team.aggiungiInvito(invito);
        team.notificaLeader(invito);

        return new EsitoDTO(true, "Invito inviato");
    }
}
