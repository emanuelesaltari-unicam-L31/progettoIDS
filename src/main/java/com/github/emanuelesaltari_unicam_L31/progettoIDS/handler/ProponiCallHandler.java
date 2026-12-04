package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarGateway;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

public class ProponiCallHandler {

    private final RichiestaSupportoPersistence richiestaSupportoPersistence;
    private final TeamPersistence teamPersistence;
    private final CalendarGateway calendarGateway;

    public ProponiCallHandler(RichiestaSupportoPersistence richiestaSupportoPersistence,
                              TeamPersistence teamPersistence,
                              CalendarGateway calendarGateway) {
        this.richiestaSupportoPersistence = richiestaSupportoPersistence;
        this.teamPersistence = teamPersistence;
        this.calendarGateway = calendarGateway;
    }

    public EsitoDTO proponiCall(int idRichiestaSupporto, String slot) {
        if (slot == null || slot.isBlank()) {
            return new EsitoDTO(false, "Slot non valido");
        }

        RichiestaSupporto richiesta = richiestaSupportoPersistence
                .ottieniRichiestaSupporto(idRichiestaSupporto);
        if (richiesta == null) {
            return new EsitoDTO(false, "Richiesta di supporto non trovata");
        }
        if (richiesta.getTeam() == null) {
            return new EsitoDTO(false, "Team non trovato");
        }

        String idCall = calendarGateway.prenotaSlot(richiesta, slot);
        if (idCall == null || idCall.isBlank()) {
            return new EsitoDTO(false, "Slot non disponibile");
        }

        richiesta.setIdCall(idCall);
        richiestaSupportoPersistence.aggiornaRichiestaSupporto(richiesta);

        Team team = teamPersistence.ottieniTeam(richiesta.getTeam().getId());
        if (team == null) {
            return new EsitoDTO(false, "Team non trovato");
        }

        team.notificaPropostaCall(richiesta);
        return new EsitoDTO(true, "Call proposta");
    }
}
