package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ModificaStatoHackathonHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.mapper.RestMapper;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class IModificaStatoHackathon {

    private final ModificaStatoHackathonHandler handler;
    private final RestMapper restMapper;

    @Autowired
    public IModificaStatoHackathon(ModificaStatoHackathonHandler handler, RestMapper restMapper) {
        this.handler = handler;
        this.restMapper = restMapper;
    }

    public IModificaStatoHackathon(ModificaStatoHackathonHandler handler) {
        this(handler, null);
    }

    @GetMapping("/organizzatore/{idOrganizzatore}")
    @Operation(summary = "Visualizza gli hackathon dell'organizzatore",
            description = "Restituisce gli hackathon gestiti dall'organizzatore indicato")
    @ApiResponse(responseCode = "200", description = "Elenco degli hackathon dell'organizzatore")
    public List<HackathonDTO> richiediHackathon(
            @Parameter(description = "Identificativo dell'organizzatore")
            @PathVariable int idOrganizzatore) {
        return handler.richiediHackathon(restMapper.toOrganizzatore(idOrganizzatore));
    }

    @GetMapping("/{idHackathon}/stato-successivo")
    @Operation(summary = "Calcola lo stato successivo",
            description = "Restituisce lo stato successivo dell'hackathon indicato")
    @ApiResponse(responseCode = "200", description = "Stato successivo calcolato")
    public StatoHackathon modificaStato(
            @Parameter(description = "Identificativo dell'hackathon")
            @PathVariable int idHackathon) {
        return handler.modificaStato(restMapper.toHackathon(idHackathon));
    }

    @PostMapping("/{idHackathon}/avanza")
    @Operation(summary = "Avanza lo stato dell'hackathon",
            description = "Avanza lo stato dell'hackathon indicato e notifica gli observer")
    @ApiResponse(responseCode = "200", description = "Esito dell'avanzamento")
    public EsitoDTO avanzaStato(
            @Parameter(description = "Identificativo dell'hackathon")
            @PathVariable int idHackathon) {
        return handler.avanzaStato(restMapper.toHackathon(idHackathon));
    }

    public List<HackathonDTO> richiediModificaStato(Organizzatore organizzatore) {
        return handler.richiediHackathon(organizzatore);
    }

    public StatoHackathon modificaStato(Hackathon hackathon) {
        return handler.modificaStato(hackathon);
    }

    public EsitoDTO avanzaStato(Hackathon hackathon) {
        return handler.avanzaStato(hackathon);
    }
}
