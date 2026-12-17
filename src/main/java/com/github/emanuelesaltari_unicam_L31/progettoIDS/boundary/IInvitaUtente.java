package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.InvitaUtenteHandler;

@RestController
public class IInvitaUtente {

    private final InvitaUtenteHandler handler;

    public IInvitaUtente(InvitaUtenteHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO invitaUtente(int idUtenteDestinatario, int idUtente) {
        return handler.invitaUtente(idUtenteDestinatario, idUtente);
    }
}
