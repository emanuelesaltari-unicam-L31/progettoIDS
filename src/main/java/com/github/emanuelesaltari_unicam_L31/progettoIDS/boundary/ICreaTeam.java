package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.CreaTeamRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.CreaTeamHandler;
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
public class ICreaTeam {

    private final CreaTeamHandler handler;

    public ICreaTeam(CreaTeamHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @Operation(summary = "Crea un team",
            description = "Crea un nuovo team e assegna il fondatore come leader")
    @ApiResponse(responseCode = "200", description = "Esito della creazione del team")
    public EsitoDTO creaTeam(@RequestBody CreaTeamRequest request) {
        return handler.creaTeam(
                request.getNome(),
                request.getDescrizione(),
                request.getCoordinatePagamento(),
                request.getIdUtente());
    }

    public EsitoDTO creaTeam(String nome, String descrizione,
                             String coordinatePagamento, int idUtente) {
        return handler.creaTeam(nome, descrizione, coordinatePagamento, idUtente);
    }
}
