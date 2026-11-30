package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;

public interface TeamPersistence {

    Team ottieniTeam(int idTeam);

    boolean isTeamPartecipante(int idTeam, int idHackathon);
}
