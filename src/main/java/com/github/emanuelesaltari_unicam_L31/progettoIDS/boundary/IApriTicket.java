package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ApriTicketHandler;

public class IApriTicket {

    private final ApriTicketHandler handler;

    public IApriTicket(ApriTicketHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO apriTicket(int idHackathon, String messaggio, int idUtente) {
        return handler.apriTicket(idHackathon, messaggio, idUtente);
    }
}
