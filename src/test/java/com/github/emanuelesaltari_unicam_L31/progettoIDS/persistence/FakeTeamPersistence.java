package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;

import java.util.ArrayList;
import java.util.List;

public class FakeTeamPersistence implements TeamPersistence {

    private final List<Team> teams = new ArrayList<>();
    private int prossimoId = 1;

    @Override
    public Team ottieniTeam(int idTeam) {
        for (Team team : teams) {
            if (team.getId() == idTeam) {
                return team;
            }
        }
        return null;
    }

    public void salva(Team team) {
        if (team.getId() == 0) {
            team.setId(prossimoId++);
        }
        if (!teams.contains(team)) {
            teams.add(team);
        }
    }

    public List<Team> tutti() {
        return List.copyOf(teams);
    }
}
