package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface HackathonPersistence extends JpaRepository<Hackathon, Integer> {

    @Query("select h from Hackathon h where h.organizzatore = ?1")
    List<Hackathon> ottieniHackathon(Organizzatore organizzatore);

    default Hackathon ottieniHackathon(int idHackathon) {
        return findById(idHackathon).orElse(null);
    }

    default List<Hackathon> ottieniTuttiHackathon() {
        return findAll();
    }

    default List<Hackathon> getHackathonStaff(Staff staff) {
        return getHackathonStaffById(staff.getId());
    }

    @Query("select distinct h from Hackathon h left join h.mentori m "
            + "where h.organizzatore.id = ?1 or h.giudice.id = ?1 or m.id = ?1")
    List<Hackathon> getHackathonStaffById(int idStaff);

    @Query("select case when count(h) > 0 then true else false end "
            + "from Hackathon h left join h.mentori m "
            + "where h.id = ?1 and (h.organizzatore.id = ?2 or h.giudice.id = ?2 or m.id = ?2)")
    boolean isStaffAssegnato(int idHackathon, int idStaff);

    @Query("select h.organizzatore from Hackathon h where h.id = ?1")
    Organizzatore ottieniOrganizzatore(int idHackathon);

    default void salvaHackathon(Hackathon hackathon) {
        save(hackathon);
    }

    default void aggiornaHackathon(Hackathon hackathon) {
        save(hackathon);
    }
}
