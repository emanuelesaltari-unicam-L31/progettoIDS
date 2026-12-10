package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;

import java.util.ArrayList;
import java.util.List;

public class FakeTeamPersistence implements TeamPersistence {

    private final List<Team> teams = new ArrayList<>();
    private final List<String> partecipazioni = new ArrayList<>();
    private final FakeHackathonPersistence hackathonPersistence;
    private int prossimoId = 1;
    private int aggiornamentiTeam;

    public FakeTeamPersistence() {
        this(null);
    }

    public FakeTeamPersistence(FakeHackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
    }

    @Override
    public Team ottieniTeam(int idTeam) {
        for (Team team : teams) {
            if (team.getId() == idTeam) {
                return team;
            }
        }
        return null;
    }

    @Override
    public Team ottieniTeamPartecipante(int idTeam, int idHackathon) {
        if (!partecipazioni.contains(idTeam + ":" + idHackathon)) {
            return null;
        }
        return ottieniTeam(idTeam);
    }

    @Override
    public boolean isTeamPartecipante(int idTeam, int idHackathon) {
        if (hackathonPersistence != null) {
            Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
            if (hackathon != null) {
                Team team = ottieniTeam(idTeam);
                return team != null && hackathon.getTeam().contains(team);
            }
        }
        return partecipazioni.contains(idTeam + ":" + idHackathon);
    }

    @Override
    public TeamMember ottieniTeamMemberByUtente(int idUtente) {
        for (Team team : teams) {
            for (TeamMember member : team.getMembers()) {
                if (member.getUtenteRiferito() != null
                        && member.getUtenteRiferito().getId() == idUtente) {
                    return member;
                }
            }
        }
        return null;
    }

    @Override
    public void salvaTeam(Team team) {
        salva(team);
    }

    @Override
    public void aggiornaTeam(Team team) {
        aggiornamentiTeam++;
    }

    public int getAggiornamentiTeam() {
        return aggiornamentiTeam;
    }

    public void salva(Team team) {
        if (team.getId() == 0) {
            team.setId(prossimoId++);
        }
        if (!teams.contains(team)) {
            teams.add(team);
        }
    }

    public void aggiungiPartecipazione(Team team, Hackathon hackathon) {
        String chiave = team.getId() + ":" + hackathon.getId();
        if (!partecipazioni.contains(chiave)) {
            partecipazioni.add(chiave);
        }
    }

    public List<Team> tutti() {
        return List.copyOf(teams);
    }
}
