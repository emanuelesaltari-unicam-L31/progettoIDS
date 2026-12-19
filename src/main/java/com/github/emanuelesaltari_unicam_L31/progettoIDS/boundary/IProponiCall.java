package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.ProponiCallRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ProponiCallHandler;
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
public class IProponiCall {

    private final ProponiCallHandler handler;

    public IProponiCall(ProponiCallHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{idRichiestaSupporto}/call")
    @Operation(summary = "Proponi una call",
            description = "Prenota uno slot sul Calendar esterno e associa il Mentore alla richiesta")
    @ApiResponse(responseCode = "200", description = "Esito della proposta di call")
    public EsitoDTO proponiCall(
            @Parameter(description = "Identificativo della richiesta di supporto")
            @PathVariable int idRichiestaSupporto,
            @RequestBody ProponiCallRequest request) {
        return handler.proponiCall(
                idRichiestaSupporto,
                request.getSlot(),
                request.getIdMentore());
    }

    public EsitoDTO proponiCall(int idRichiestaSupporto, String slot, int idMentore) {
        return handler.proponiCall(idRichiestaSupporto, slot, idMentore);
    }
}
