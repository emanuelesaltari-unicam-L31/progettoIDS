package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaHackathonStaffHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;

import java.util.List;

public class IVisualizzaHackathonStaff {

    private final VisualizzaHackathonStaffHandler handler;

    public IVisualizzaHackathonStaff(VisualizzaHackathonStaffHandler handler) {
        this.handler = handler;
    }

    public List<HackathonDTO> richiediVisualizzazione(Staff staff) {
        return handler.richiediHackathonStaff(staff);
    }
}
