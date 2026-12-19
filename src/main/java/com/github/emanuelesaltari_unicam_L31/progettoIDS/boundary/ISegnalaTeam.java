package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SegnalaTeamRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.SegnalaTeamHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/segnalazioni")
@Tag(name = "Supporto", description = "Gestione di ticket, call e segnalazioni")
public class ISegnalaTeam {

    private final SegnalaTeamHandler handler;

    public ISegnalaTeam(SegnalaTeamHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @Operation(summary = "Segnala un team",
            description = "Registra una segnalazione di un team partecipante all'hackathon")
    @ApiResponse(responseCode = "200", description = "Esito della segnalazione")
    public EsitoDTO segnalaTeam(@RequestBody SegnalaTeamRequest request) {
        return handler.segnalaTeam(
                request.getIdHackathon(),
                request.getIdTeam(),
                request.getMotivazione());
    }

    public EsitoDTO segnalaTeam(int idHackathon, int idTeam, String motivazione) {
        return handler.segnalaTeam(idHackathon, idTeam, motivazione);
    }
}
