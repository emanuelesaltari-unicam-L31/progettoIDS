package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class TeamMember implements Subscriber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @OneToOne
    @JoinColumn(name = "utente_id")
    private Utente utenteRiferito;
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;
    @Column(nullable = false)
    private boolean isLeader;
    @Transient
    private final List<Invito> invitiRicevuti = new ArrayList<>();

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

    public void notificaNuovoInvito(Invito invito) {
        if (invito != null && !invitiRicevuti.contains(invito)) {
            invitiRicevuti.add(invito);
        }
    }

    public List<Invito> getInvitiRicevuti() {
        return Collections.unmodifiableList(invitiRicevuti);
    }

    @Override
    public void update(Hackathon context) {
        // Il membro non mantiene stato locale da aggiornare in questa iterazione.
    }
}
