package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarGateway;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class AccettaCallHandler {

    private final TeamPersistence teamPersistence;
    private final RichiestaSupportoPersistence richiestaSupportoPersistence;
    private final CalendarGateway calendarGateway;

    public AccettaCallHandler(TeamPersistence teamPersistence,
                              RichiestaSupportoPersistence richiestaSupportoPersistence,
                              CalendarGateway calendarGateway) {
        this.teamPersistence = teamPersistence;
        this.richiestaSupportoPersistence = richiestaSupportoPersistence;
        this.calendarGateway = calendarGateway;
    }

    public EsitoDTO accettaCall(int idRichiestaSupporto, int idUtente) {
        TeamMember teamMember = teamPersistence.ottieniTeamMemberByUtente(idUtente);
        RichiestaSupporto richiesta = richiestaSupportoPersistence
                .ottieniRichiestaSupporto(idRichiestaSupporto);

        if (!checkCallAccettabile(teamMember, richiesta)) {
            return new EsitoDTO(false, "Call non accettabile");
        }

        if (!calendarGateway.confermaSlot(richiesta)) {
            return new EsitoDTO(false, "Slot non disponibile");
        }

        richiesta.setCallAccettata(true);
        richiestaSupportoPersistence.aggiornaRichiestaSupporto(richiesta);

        Mentore mentore = richiesta.getMentore();
        if (mentore != null) {
            mentore.notificaAccettazioneCall(richiesta);
        }

        return new EsitoDTO(true, "Call accettata");
    }

    private boolean checkCallAccettabile(TeamMember teamMember, RichiestaSupporto richiesta) {
        if (teamMember == null || !teamMember.isLeader()) {
            return false;
        }
        if (richiesta == null || richiesta.getTeam() == null
                || teamMember.getTeam() == null) {
            return false;
        }
        if (!richiesta.getTeam().equals(teamMember.getTeam())) {
            return false;
        }
        if (richiesta.getIdCall() == null || richiesta.getIdCall().isBlank()) {
            return false;
        }
        return !richiesta.isCallAccettata();
    }
}
