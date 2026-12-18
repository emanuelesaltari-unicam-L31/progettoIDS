package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.CreaHackathonRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.CreaHackathonHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class ICreaHackathon {

    private final CreaHackathonHandler handler;
    private final RestMapper restMapper;

    @Autowired
    public ICreaHackathon(CreaHackathonHandler handler, RestMapper restMapper) {
        this.handler = handler;
        this.restMapper = restMapper;
    }

    public ICreaHackathon(CreaHackathonHandler handler) {
        this(handler, null);
    }

    @PostMapping
    @Operation(summary = "Crea un hackathon",
            description = "Crea un nuovo hackathon con staff, date e informazioni pubbliche")
    @ApiResponse(responseCode = "200", description = "Esito della creazione")
    public EsitoDTO creaHackathon(@RequestBody CreaHackathonRequest request) {
        return handler.creaHackathon(restMapper.toHackathonDTO(request));
    }

    public EsitoDTO creaHackathon(HackathonDTO hackathonDTO) {
        return handler.creaHackathon(hackathonDTO);
    }
}
