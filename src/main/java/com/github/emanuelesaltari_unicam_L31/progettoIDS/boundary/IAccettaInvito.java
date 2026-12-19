package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.AccettaInvitoRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AccettaInvitoHandler;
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
@RequestMapping("/api/inviti")
@Tag(name = "Inviti", description = "Gestione degli inviti ai team")
public class IAccettaInvito {

    private final AccettaInvitoHandler handler;

    public IAccettaInvito(AccettaInvitoHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{idInvito}/accetta")
    @Operation(summary = "Accetta un invito",
            description = "Accetta l'invito e aggiunge l'utente al team come membro non leader")
    @ApiResponse(responseCode = "200", description = "Esito dell'accettazione dell'invito")
    public EsitoDTO accettaInvito(
            @Parameter(description = "Identificativo dell'invito") @PathVariable int idInvito,
            @RequestBody AccettaInvitoRequest request) {
        return handler.accettaInvito(idInvito, request.getIdUtente());
    }

    public EsitoDTO accettaInvito(int idInvito, int idUtente) {
        return handler.accettaInvito(idInvito, idUtente);
    }
}
