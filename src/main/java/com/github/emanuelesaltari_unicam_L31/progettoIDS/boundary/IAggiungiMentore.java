package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.AggiungiMentoreRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.MentoreDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AggiungiMentoreHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.mapper.RestMapper;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class IAggiungiMentore {

    private final AggiungiMentoreHandler handler;
    private final RestMapper restMapper;

    @Autowired
    public IAggiungiMentore(AggiungiMentoreHandler handler, RestMapper restMapper) {
        this.handler = handler;
        this.restMapper = restMapper;
    }

    public IAggiungiMentore(AggiungiMentoreHandler handler) {
        this(handler, null);
    }

    @GetMapping("/mentori/organizzatore/{idOrganizzatore}")
    @Operation(summary = "Visualizza gli hackathon per l'aggiunta mentori",
            description = "Restituisce gli hackathon dell'organizzatore selezionabile per aggiungere mentori")
    @ApiResponse(responseCode = "200", description = "Elenco degli hackathon dell'organizzatore")
    public List<HackathonDTO> richiediHackathon(
            @Parameter(description = "Identificativo dell'organizzatore")
            @PathVariable int idOrganizzatore) {
        return handler.richiediHackathon(restMapper.toOrganizzatore(idOrganizzatore));
    }

    @GetMapping("/{idHackathon}/mentori")
    @Operation(summary = "Visualizza i mentori dell'hackathon",
            description = "Seleziona l'hackathon e restituisce i mentori attualmente assegnati")
    @ApiResponse(responseCode = "200", description = "Elenco dei mentori dell'hackathon")
    public List<MentoreDTO> selezionaHackathon(
            @Parameter(description = "Identificativo dell'hackathon")
            @PathVariable int idHackathon) {
        return handler.selezionaHackathon(restMapper.toHackathon(idHackathon));
    }

    @PostMapping("/{idHackathon}/mentori")
    @Operation(summary = "Aggiungi mentori all'hackathon",
            description = "Aggiunge i mentori indicati all'hackathon selezionato")
    @ApiResponse(responseCode = "200", description = "Esito dell'aggiunta dei mentori")
    public EsitoDTO aggiungiMentore(
            @Parameter(description = "Identificativo dell'hackathon")
            @PathVariable int idHackathon,
            @RequestBody AggiungiMentoreRequest request) {
        handler.selezionaHackathon(restMapper.toHackathon(idHackathon));
        return handler.aggiungiMentore(restMapper.toMentori(request.getIdMentori()));
    }

    public List<HackathonDTO> richiediHackathon(Organizzatore organizzatore) {
        return handler.richiediHackathon(organizzatore);
    }

    public List<MentoreDTO> selezionaHackathon(Hackathon hackathon) {
        return handler.selezionaHackathon(hackathon);
    }

    public EsitoDTO aggiungiMentore(List<Mentore> mentori) {
        return handler.aggiungiMentore(mentori);
    }
}
