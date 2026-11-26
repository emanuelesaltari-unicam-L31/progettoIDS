package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;

import java.util.List;

public interface HackathonPersistence {

    List<Hackathon> ottieniHackathon(Organizzatore organizzatore);

    Hackathon ottieniHackathon(int idHackathon);

    List<Hackathon> getHackathonStaff(Staff staff);

    boolean isStaffAssegnato(int idHackathon, int idStaff);

    void salvaHackathon(Hackathon hackathon);

    void aggiornaHackathon(Hackathon hackathon);
}
