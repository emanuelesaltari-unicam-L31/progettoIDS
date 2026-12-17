package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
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
