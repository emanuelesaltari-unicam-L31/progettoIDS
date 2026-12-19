package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.InvitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaInvitiHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inviti")
@Tag(name = "Inviti", description = "Gestione degli inviti ai team")
public class IVisualizzaInviti {

    private final VisualizzaInvitiHandler handler;

    public IVisualizzaInviti(VisualizzaInvitiHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/{idUtente}")
    @Operation(summary = "Visualizza gli inviti di un utente",
            description = "Restituisce l'elenco degli inviti ricevuti dall'utente indicato")
    @ApiResponse(responseCode = "200", description = "Elenco degli inviti dell'utente")
    public List<InvitoDTO> visualizzaInviti(
            @Parameter(description = "Identificativo dell'utente") @PathVariable int idUtente) {
        return handler.visualizzaInviti(idUtente);
    }
}
