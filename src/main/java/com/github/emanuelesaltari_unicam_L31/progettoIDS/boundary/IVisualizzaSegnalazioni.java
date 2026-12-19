package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SegnalazioneTeamDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaSegnalazioniHandler;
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
@RequestMapping("/api/segnalazioni")
@Tag(name = "Supporto", description = "Gestione di ticket, call e segnalazioni")
public class IVisualizzaSegnalazioni {

    private final VisualizzaSegnalazioniHandler handler;

    public IVisualizzaSegnalazioni(VisualizzaSegnalazioniHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    @Operation(summary = "Visualizza le segnalazioni di un hackathon",
            description = "Restituisce le segnalazioni dell'hackathon all'organizzatore proprietario")
    @ApiResponse(responseCode = "200", description = "Elenco delle segnalazioni")
    public List<SegnalazioneTeamDTO> visualizzaSegnalazioni(
            @Parameter(description = "Identificativo dell'hackathon")
            @RequestParam int idHackathon,
            @Parameter(description = "Identificativo dell'organizzatore")
            @RequestParam int idOrganizzatore) {
        return handler.visualizzaSegnalazioni(idHackathon, idOrganizzatore);
    }
}
