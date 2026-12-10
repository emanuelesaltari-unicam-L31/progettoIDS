package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Team implements Subscriber {

    private int id;
    private final String nome;
    private String descrizione;
    private String coordinatePagamento;
    private TeamMember leader;
    private final List<TeamMember> members = new ArrayList<>();
    private final List<Hackathon> hackathons = new ArrayList<>();
    private final List<Invito> inviti = new ArrayList<>();
    private final List<Subscriber> subscribers = new ArrayList<>();
    private final Map<Hackathon, List<Subscriber>> subscribersByHackathon = new HashMap<>();
    private final List<RichiestaSupporto> proposteCall = new ArrayList<>();

    public Team(String nome) {
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public TeamMember getLeader() {
        return leader;
    }

    public List<TeamMember> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public void aggiungiMember(TeamMember member) {
        if (member != null && !members.contains(member)) {
            members.add(member);
            member.setTeam(this);
        }
    }

    public void impostaLeader(TeamMember member) {
        if (member != null && members.contains(member)) {
            leader = member;
        }
    }

    public List<Hackathon> getHackathons() {
        return Collections.unmodifiableList(hackathons);
    }

    public void aggiungiHackathon(Hackathon hackathon) {
        if (hackathon != null && !hackathons.contains(hackathon)) {
            hackathons.add(hackathon);
        }
    }

    public void aggiungiInvito(Invito invito) {
        if (invito != null && !inviti.contains(invito)) {
            inviti.add(invito);
        }
    }

    public void rimuoviInvito(Invito invito) {
        inviti.remove(invito);
    }

    public List<Invito> getInviti() {
        return Collections.unmodifiableList(inviti);
    }

    public void notificaLeader(Invito invito) {
        if (leader != null) {
            leader.notificaNuovoInvito(invito);
        }
    }

    public String getCoordinatePagamento() {
        return coordinatePagamento;
    }

    public void setCoordinatePagamento(String coordinatePagamento) {
        this.coordinatePagamento = coordinatePagamento;
    }

    public void subscribe(Subscriber subscriber) {
        if (subscriber != null && !subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }

    public void subscribe(Subscriber subscriber, Hackathon hackathon) {
        if (subscriber == null || hackathon == null) {
            return;
        }
        List<Subscriber> iscritti = subscribersByHackathon.computeIfAbsent(
                hackathon, chiave -> new ArrayList<>());
        if (!iscritti.contains(subscriber)) {
            iscritti.add(subscriber);
        }
    }

    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
    }

    public void notifySubscribers() {
        notifica(null);
    }

    public void notifySegnalazione(Hackathon hackathon) {
        List<Subscriber> iscritti = subscribersByHackathon.get(hackathon);
        if (iscritti == null) {
            return;
        }
        for (Subscriber subscriber : new ArrayList<>(iscritti)) {
            subscriber.update(hackathon);
        }
    }

    public void notifyIscrizione(Hackathon hackathon) {
        notifica(hackathon);
    }

    public void notificaPropostaCall(RichiestaSupporto richiestaSupporto) {
        if (richiestaSupporto != null && !proposteCall.contains(richiestaSupporto)) {
            proposteCall.add(richiestaSupporto);
        }
    }

    public List<RichiestaSupporto> getProposteCall() {
        return Collections.unmodifiableList(proposteCall);
    }

    private void notifica(Hackathon context) {
        for (Subscriber subscriber : new ArrayList<>(subscribers)) {
            subscriber.update(context);
        }
    }

    @Override
    public void update(Hackathon context) {
        // Il team non mantiene stato locale da aggiornare in questa iterazione.
    }
}
