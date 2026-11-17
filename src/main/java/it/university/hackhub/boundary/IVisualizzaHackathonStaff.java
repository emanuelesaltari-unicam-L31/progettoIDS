package it.university.hackhub.boundary;

import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.handler.VisualizzaHackathonStaffHandler;
import it.university.hackhub.model.Staff;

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
