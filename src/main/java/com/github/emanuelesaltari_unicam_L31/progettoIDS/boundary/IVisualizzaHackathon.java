package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaHackathonHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class IVisualizzaHackathon {

    private final VisualizzaHackathonHandler handler;

    public IVisualizzaHackathon(VisualizzaHackathonHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    @Operation(summary = "Visualizza gli hackathon",
            description = "Restituisce l'elenco pubblico degli hackathon con le informazioni principali")
    @ApiResponse(responseCode = "200", description = "Elenco degli hackathon restituito")
    public List<HackathonDTO> visualizzaHackathon() {
        return handler.visualizzaHackathon();
    }
}
