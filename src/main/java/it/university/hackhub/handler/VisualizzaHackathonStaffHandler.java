package it.university.hackhub.handler;

import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Staff;
import it.university.hackhub.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

public class VisualizzaHackathonStaffHandler {

    private final HackathonPersistence hackathonPersistence;

    public VisualizzaHackathonStaffHandler(HackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
    }

    public List<HackathonDTO> richiediHackathonStaff(Staff staff) {
        if (staff == null) {
            return List.of();
        }

        List<Hackathon> hackathons = hackathonPersistence.getHackathonStaff(staff);
        if (hackathons == null) {
            return List.of();
        }

        List<HackathonDTO> risultato = new ArrayList<>();
        for (Hackathon hackathon : hackathons) {
            risultato.add(new HackathonDTO(hackathon.getNome(), hackathon.getStato()));
        }
        return risultato;
    }
}
