package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.InvitaUtenteRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.InvitaUtenteHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inviti")
@Tag(name = "Inviti", description = "Gestione degli inviti ai team")
public class IInvitaUtente {

    private final InvitaUtenteHandler handler;

    public IInvitaUtente(InvitaUtenteHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @Operation(summary = "Invita un utente in un team",
            description = "Crea un invito per l'utente destinatario e notifica il leader del team")
    @ApiResponse(responseCode = "200", description = "Esito dell'invio dell'invito")
    public EsitoDTO invitaUtente(@RequestBody InvitaUtenteRequest request) {
        return handler.invitaUtente(request.getIdUtenteDestinatario(), request.getIdUtente());
    }

    public EsitoDTO invitaUtente(int idUtenteDestinatario, int idUtente) {
        return handler.invitaUtente(idUtenteDestinatario, idUtente);
    }
}
