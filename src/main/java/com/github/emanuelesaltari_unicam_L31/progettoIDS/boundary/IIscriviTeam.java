package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.IscriviTeamRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.IscriviTeamHandler;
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
public class IIscriviTeam {

    private final IscriviTeamHandler handler;

    public IIscriviTeam(IscriviTeamHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/iscrizione")
    @Operation(summary = "Iscrivi un team a un hackathon",
            description = "Iscrive il team del leader indicato all'hackathon selezionato")
    @ApiResponse(responseCode = "200", description = "Esito dell'iscrizione del team")
    public EsitoDTO iscriviTeam(@RequestBody IscriviTeamRequest request) {
        return handler.iscriviTeam(request.getIdHackathon(), request.getIdUtente());
    }

    public EsitoDTO iscriviTeam(int idHackathon, int idUtente) {
        return handler.iscriviTeam(idHackathon, idUtente);
    }
}
