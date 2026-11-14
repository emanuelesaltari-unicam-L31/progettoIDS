package it.university.hackhub.persistence;

import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Organizzatore;
import it.university.hackhub.model.Staff;

import java.util.List;

public interface HackathonPersistence {

    List<Hackathon> ottieniHackathon(Organizzatore organizzatore);

    Hackathon ottieniHackathon(int idHackathon);

    List<Hackathon> getHackathonStaff(Staff staff);

    void salvaHackathon(Hackathon hackathon);
}
