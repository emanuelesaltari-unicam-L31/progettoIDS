package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;

import java.util.ArrayList;
import java.util.List;

public class FakeHackathonPersistence implements HackathonPersistence {

    private final List<Hackathon> hackathons = new ArrayList<>();
    private int prossimoId = 1;
    private int aggiornamenti;

    @Override
    public List<Hackathon> ottieniHackathon(Organizzatore organizzatore) {
        List<Hackathon> risultato = new ArrayList<>();
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getOrganizzatore() == organizzatore) {
                risultato.add(hackathon);
            }
        }
        return risultato;
    }

    @Override
    public Hackathon ottieniHackathon(int idHackathon) {
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getId() == idHackathon) {
                return hackathon;
            }
        }
        return null;
    }

    @Override
    public List<Hackathon> getHackathonStaff(Staff staff) {
        List<Hackathon> risultato = new ArrayList<>();
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getOrganizzatore() == staff
                    || hackathon.getGiudice() == staff
                    || hackathon.getMentori().contains(staff)) {
                risultato.add(hackathon);
            }
        }
        return risultato;
    }

    @Override
    public boolean isStaffAssegnato(int idHackathon, int idStaff) {
        Hackathon hackathon = ottieniHackathon(idHackathon);
        if (hackathon == null) {
            return false;
        }
        if (stessoStaff(hackathon.getOrganizzatore(), idStaff)
                || stessoStaff(hackathon.getGiudice(), idStaff)) {
            return true;
        }
        for (Mentore mentore : hackathon.getMentori()) {
            if (stessoStaff(mentore, idStaff)) {
                return true;
            }
        }
        return false;
    }

    private boolean stessoStaff(Staff staff, int idStaff) {
        return staff != null && staff.getId() == idStaff;
    }

    @Override
    public void salvaHackathon(Hackathon hackathon) {
        if (hackathon.getId() == 0) {
            hackathon.setId(prossimoId++);
        }
        if (!hackathons.contains(hackathon)) {
            hackathons.add(hackathon);
        }
    }

    @Override
    public void aggiornaHackathon(Hackathon hackathon) {
        aggiornamenti++;
    }

    public int getAggiornamenti() {
        return aggiornamenti;
    }

    public List<Hackathon> tutti() {
        return List.copyOf(hackathons);
    }
}
