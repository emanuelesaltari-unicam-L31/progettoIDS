package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TeamPersistence extends JpaRepository<Team, Integer> {

    default Team ottieniTeam(int idTeam) {
        return findById(idTeam).orElse(null);
    }

    @Query("select t from Team t join t.hackathons h where t.id = ?1 and h.id = ?2")
    Team ottieniTeamPartecipante(int idTeam, int idHackathon);

    @Query("select case when count(t) > 0 then true else false end "
            + "from Team t join t.hackathons h where t.id = ?1 and h.id = ?2")
    boolean isTeamPartecipante(int idTeam, int idHackathon);

    @Query("select tm from TeamMember tm where tm.utenteRiferito.id = ?1")
    TeamMember ottieniTeamMemberByUtente(int idUtente);

    default void salvaTeam(Team team) {
        save(team);
    }

    default void aggiornaTeam(Team team) {
        save(team);
    }
}
