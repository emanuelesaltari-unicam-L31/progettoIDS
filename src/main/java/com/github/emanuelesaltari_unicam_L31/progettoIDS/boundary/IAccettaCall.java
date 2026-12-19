package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.AccettaCallRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AccettaCallHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/richieste")
@Tag(name = "Supporto", description = "Gestione di ticket, call e segnalazioni")
public class IAccettaCall {

    private final AccettaCallHandler handler;

    public IAccettaCall(AccettaCallHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{idRichiestaSupporto}/accetta-call")
    @Operation(summary = "Accetta la call proposta",
            description = "Conferma lo slot sul Calendar e registra l'accettazione della call")
    @ApiResponse(responseCode = "200", description = "Esito dell'accettazione della call")
    public EsitoDTO accettaCall(
            @Parameter(description = "Identificativo della richiesta di supporto")
            @PathVariable int idRichiestaSupporto,
            @RequestBody AccettaCallRequest request) {
        return handler.accettaCall(idRichiestaSupporto, request.getIdUtente());
    }

    public EsitoDTO accettaCall(int idRichiestaSupporto, int idUtente) {
        return handler.accettaCall(idRichiestaSupporto, idUtente);
    }
}
