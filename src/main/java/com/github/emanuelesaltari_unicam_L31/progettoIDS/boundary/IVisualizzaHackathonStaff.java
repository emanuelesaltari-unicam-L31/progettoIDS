package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaHackathonStaffHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.mapper.RestMapper;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hackathon")
@Tag(name = "Hackathon", description = "Gestione degli hackathon")
public class IVisualizzaHackathonStaff {

    private final VisualizzaHackathonStaffHandler handler;
    private final RestMapper restMapper;

    @Autowired
    public IVisualizzaHackathonStaff(VisualizzaHackathonStaffHandler handler, RestMapper restMapper) {
        this.handler = handler;
        this.restMapper = restMapper;
    }

    public IVisualizzaHackathonStaff(VisualizzaHackathonStaffHandler handler) {
        this(handler, null);
    }

    @GetMapping("/staff/{idStaff}")
    @Operation(summary = "Visualizza gli hackathon dello staff",
            description = "Restituisce gli hackathon assegnati al membro dello staff indicato")
    @ApiResponse(responseCode = "200", description = "Elenco degli hackathon dello staff")
    public List<HackathonDTO> richiediHackathonStaff(
            @Parameter(description = "Identificativo dello staff") @PathVariable int idStaff) {
        return handler.richiediHackathonStaff(restMapper.toStaff(idStaff));
    }

    public List<HackathonDTO> richiediVisualizzazione(Staff staff) {
        return handler.richiediHackathonStaff(staff);
    }
}
