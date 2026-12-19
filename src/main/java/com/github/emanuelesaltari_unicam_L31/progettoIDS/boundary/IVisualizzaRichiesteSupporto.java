package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RichiestaSupportoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaRichiesteSupportoHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/richieste")
@Tag(name = "Supporto", description = "Gestione di ticket, call e segnalazioni")
public class IVisualizzaRichiesteSupporto {

    private final VisualizzaRichiesteSupportoHandler handler;

    public IVisualizzaRichiesteSupporto(VisualizzaRichiesteSupportoHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    @Operation(summary = "Visualizza le richieste di supporto",
            description = "Restituisce le richieste di supporto dell'hackathon visibili allo staff")
    @ApiResponse(responseCode = "200", description = "Elenco delle richieste di supporto")
    public List<RichiestaSupportoDTO> visualizzaRichiesteSupporto(
            @Parameter(description = "Identificativo dello staff")
            @RequestParam int idStaff,
            @Parameter(description = "Identificativo dell'hackathon")
            @RequestParam int idHackathon) {
        return handler.richiediRichiesteSupporto(idStaff, idHackathon);
    }
}
