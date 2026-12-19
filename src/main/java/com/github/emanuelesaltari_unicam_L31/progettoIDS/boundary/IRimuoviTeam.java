package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RimuoviTeamRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.RimuoviTeamHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/team")
@Tag(name = "Team", description = "Gestione dei team e delle iscrizioni")
public class IRimuoviTeam {

    private final RimuoviTeamHandler handler;

    public IRimuoviTeam(RimuoviTeamHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/rimozione")
    @Operation(summary = "Rimuovi un team da un hackathon",
            description = "Rimuove l'iscrizione del team e le sue sottomissioni per l'hackathon")
    @ApiResponse(responseCode = "200", description = "Esito della rimozione del team")
    public EsitoDTO rimuoviTeam(@RequestBody RimuoviTeamRequest request) {
        return handler.rimuoviTeam(request.getIdHackathon(), request.getIdTeam());
    }

    public EsitoDTO rimuoviTeam(int idHackathon, int idTeam) {
        return handler.rimuoviTeam(idHackathon, idTeam);
    }
}
