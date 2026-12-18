package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ProclamaVincitoreHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class IProclamaVincitore {

    private final ProclamaVincitoreHandler handler;

    public IProclamaVincitore(ProclamaVincitoreHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{idHackathon}/vincitore/{idTeam}")
    @Operation(summary = "Proclama il team vincitore",
            description = "Proclama il team vincitore dell'hackathon ed eroga il premio")
    @ApiResponse(responseCode = "200", description = "Esito della proclamazione")
    public EsitoDTO proclamaVincitore(
            @Parameter(description = "Identificativo dell'hackathon")
            @PathVariable int idHackathon,
            @Parameter(description = "Identificativo del team vincitore")
            @PathVariable int idTeam) {
        return handler.proclamaVincitore(idHackathon, idTeam);
    }
}
