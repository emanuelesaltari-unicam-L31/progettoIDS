package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team implements Subscriber {

    private int id;
    private final String nome;
    private String coordinatePagamento;
    private final List<Subscriber> subscribers = new ArrayList<>();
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

    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
    }

    public void notifySubscribers() {
        notifica(null);
    }

    public void notifySegnalazione(Hackathon hackathon) {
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
