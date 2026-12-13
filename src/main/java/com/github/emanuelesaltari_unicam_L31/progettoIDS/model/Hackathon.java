package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Hackathon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nome;
    @Enumerated(EnumType.STRING)
    private StatoHackathon stato;
    private String regolamento;
    private LocalDateTime scadenzaIscrizioni;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;
    private String luogo;
    private double premioDenaro;
    private int maxNumTeam;
    @ManyToOne
    @JoinColumn(name = "organizzatore_id")
    private Organizzatore organizzatore;
    @ManyToOne
    @JoinColumn(name = "giudice_id")
    private Giudice giudice;
    @ManyToMany
    @JoinTable(name = "hackathon_mentori",
            joinColumns = @JoinColumn(name = "hackathon_id"),
            inverseJoinColumns = @JoinColumn(name = "mentore_id"))
    private List<Mentore> mentori = new ArrayList<>();
    @ManyToMany
    @JoinTable(name = "hackathon_team",
            joinColumns = @JoinColumn(name = "hackathon_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id"))
    private List<Team> team = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "team_vincitore_id")
    private Team teamVincitore;
    @Transient
    private final List<Subscriber> subscribers = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public StatoHackathon getStato() {
        return stato;
    }

    public StatoHackathon getStatoSuccessivo() {
        if (stato == null) {
            return null;
        }
        return switch (stato) {
            case ISCRIZIONE -> StatoHackathon.CORSO;
            case CORSO -> StatoHackathon.VALUTAZIONE;
            case VALUTAZIONE -> StatoHackathon.CONCLUSO;
            case CONCLUSO -> null;
        };
    }

    public String getRegolamento() {
        return regolamento;
    }

    public LocalDateTime getScadenzaIscrizioni() {
        return scadenzaIscrizioni;
    }

    public LocalDateTime getDataInizio() {
        return dataInizio;
    }

    public LocalDateTime getDataFine() {
        return dataFine;
    }

    public String getLuogo() {
        return luogo;
    }

    public double getPremioDenaro() {
        return premioDenaro;
    }

    public int getMaxNumTeam() {
        return maxNumTeam;
    }

    public Organizzatore getOrganizzatore() {
        return organizzatore;
    }

    public Giudice getGiudice() {
        return giudice;
    }

    public List<Mentore> getMentori() {
        return Collections.unmodifiableList(mentori);
    }

    public List<Team> getTeam() {
        return Collections.unmodifiableList(team);
    }

    public void aggiungiTeam(Team team) {
        if (team != null && !this.team.contains(team)) {
            this.team.add(team);
            team.aggiungiHackathon(this);
            subscribe(team);
        }
    }

    public void rimuoviTeam(Team team) {
        if (team != null) {
            this.team.remove(team);
        }
    }

    public Team getTeamVincitore() {
        return teamVincitore;
    }

    public void setTeamVincitore(Team team) {
        this.teamVincitore = team;
    }

    public void removeTeamVincitore() {
        this.teamVincitore = null;
    }

    public void notifyVincitore() {
        notifySubscribers();
    }

    public void impostaStato(StatoHackathon stato) {
        this.stato = stato;
    }

    public void impostaStaff(Organizzatore organizzatore, Giudice giudice, List<Mentore> mentori) {
        this.organizzatore = organizzatore;
        this.giudice = giudice;
        this.mentori.clear();

        if (organizzatore != null) {
            organizzatore.addHackathon(this);
            subscribe(organizzatore);
        }
        if (giudice != null) {
            giudice.addHackathon(this);
            subscribe(giudice);
        }
        if (mentori != null) {
            for (Mentore mentore : mentori) {
                if (mentore != null) {
                    this.mentori.add(mentore);
                    mentore.addHackathon(this);
                    subscribe(mentore);
                }
            }
        }
    }

    public void impostaNome(String nome) {
        this.nome = nome;
    }

    public void impostaRegole(String regolamento) {
        this.regolamento = regolamento;
    }

    public void impostaLuogo(String luogo) {
        this.luogo = luogo;
    }

    public void impostaScadenzaIscrizioni(LocalDateTime scadenzaIscrizioni) {
        this.scadenzaIscrizioni = scadenzaIscrizioni;
    }

    public void impostaInizioFine(LocalDateTime dataInizio, LocalDateTime dataFine) {
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
    }

    public void impostaPremio(double premioDenaro) {
        this.premioDenaro = premioDenaro;
    }

    public void impostaDimensioneTeam(int maxNumTeam) {
        this.maxNumTeam = maxNumTeam;
    }

    public void aggiungiMentore(Mentore mentore) {
        if (mentore != null && !mentori.contains(mentore)) {
            mentori.add(mentore);
            mentore.addHackathon(this);
            subscribe(mentore);
        }
    }

    public boolean avanzaStato() {
        if (stato == null || stato == StatoHackathon.CONCLUSO) {
            return false;
        }
        StatoHackathon statoSuccessivo = getStatoSuccessivo();
        if (statoSuccessivo == null) {
            return false;
        }
        if (statoSuccessivo == StatoHackathon.CONCLUSO && teamVincitore == null) {
            return false;
        }
        stato = statoSuccessivo;
        return true;
    }

    public void subscribe(Subscriber subscriber) {
        if (subscriber != null && !subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }

    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
    }

    public void notifyAggiuntaMentore(List<Mentore> mentori) {
        if (mentori == null || mentori.isEmpty()) {
            return;
        }
        notifySubscribers();
    }

    public void notifyAggiornamentoStato() {
        notifySubscribers();
    }

    public void notifySubscribers() {
        for (Subscriber subscriber : new ArrayList<>(subscribers)) {
            subscriber.update(this);
        }
    }
}
