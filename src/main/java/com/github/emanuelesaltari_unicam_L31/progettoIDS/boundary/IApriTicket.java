package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.ApriTicketRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ApriTicketHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ticket")
@Tag(name = "Supporto", description = "Gestione di ticket, call e segnalazioni")
public class IApriTicket {

    private final ApriTicketHandler handler;

    public IApriTicket(ApriTicketHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @Operation(summary = "Apri un ticket di supporto",
            description = "Crea una richiesta di supporto per il team iscritto all'hackathon")
    @ApiResponse(responseCode = "200", description = "Esito della creazione del ticket")
    public EsitoDTO apriTicket(@RequestBody ApriTicketRequest request) {
        return handler.apriTicket(
                request.getIdHackathon(),
                request.getMessaggio(),
                request.getIdUtente());
    }

    public EsitoDTO apriTicket(int idHackathon, String messaggio, int idUtente) {
        return handler.apriTicket(idHackathon, messaggio, idUtente);
    }
}
