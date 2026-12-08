package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class TeamMember implements Subscriber {

    private int id;
    private Utente utenteRiferito;
    private Team team;
    private boolean isLeader;

    public TeamMember() {
    }

    public void compila(int idUtente, boolean isLeader) {
        if (utenteRiferito != null && utenteRiferito.getId() != idUtente) {
            throw new IllegalArgumentException("Utente della membership non coerente");
        }
        this.isLeader = isLeader;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Utente getUtenteRiferito() {
        return utenteRiferito;
    }

    public void setUtenteRiferito(Utente utenteRiferito) {
        this.utenteRiferito = utenteRiferito;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public boolean isLeader() {
        return isLeader;
    }

    @Override
    public void update(Hackathon context) {
        // Il membro non mantiene stato locale da aggiornare in questa iterazione.
    }
}
