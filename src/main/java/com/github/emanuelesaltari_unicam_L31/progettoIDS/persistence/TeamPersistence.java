package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;

public interface TeamPersistence {

    Team ottieniTeam(int idTeam);

    Team ottieniTeamPartecipante(int idTeam, int idHackathon);

    boolean isTeamPartecipante(int idTeam, int idHackathon);

    TeamMember ottieniTeamMemberByUtente(int idUtente);

    void salvaTeam(Team team);

    void aggiornaTeam(Team team);
}
