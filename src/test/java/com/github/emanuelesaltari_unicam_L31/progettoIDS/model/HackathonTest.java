package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HackathonTest {

    private Hackathon hackathon;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;

    @BeforeEach
    void setUp() {
        hackathon = new Hackathon();
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentore = new Mentore("mentore", "password");
    }

    @Test
    void loStatoSuccessivoSegueIlCicloDiVita() {
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        assertEquals(StatoHackathon.CORSO, hackathon.getStatoSuccessivo());

        hackathon.impostaStato(StatoHackathon.CORSO);
        assertEquals(StatoHackathon.VALUTAZIONE, hackathon.getStatoSuccessivo());

        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);
        assertEquals(StatoHackathon.CONCLUSO, hackathon.getStatoSuccessivo());

        hackathon.impostaStato(StatoHackathon.CONCLUSO);
        assertNull(hackathon.getStatoSuccessivo());
    }

    @Test
    void avanzaStatoPassaAlloStatoSuccessivo() {
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);

        assertTrue(hackathon.avanzaStato());
        assertEquals(StatoHackathon.CORSO, hackathon.getStato());
    }

    @Test
    void nonAvanzaUnHackathonGiaConcluso() {
        hackathon.impostaStato(StatoHackathon.CONCLUSO);

        assertFalse(hackathon.avanzaStato());
        assertEquals(StatoHackathon.CONCLUSO, hackathon.getStato());
    }

    @Test
    void nonConcludeUnHackathonSenzaVincitore() {
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);

        assertFalse(hackathon.avanzaStato());
        assertEquals(StatoHackathon.VALUTAZIONE, hackathon.getStato());
    }

    @Test
    void impostaStaffAssegnaStaffEStatoAgliHackathon() {
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));

        assertEquals(organizzatore, hackathon.getOrganizzatore());
        assertEquals(giudice, hackathon.getGiudice());
        assertTrue(hackathon.getMentori().contains(mentore));
        assertTrue(organizzatore.getHackathon().contains(hackathon));
        assertTrue(giudice.getHackathon().contains(hackathon));
        assertTrue(mentore.getHackathon().contains(hackathon));
    }

    @Test
    void rimuoviTeamRimuoveIlTeamDallHackathon() {
        Team team = new Team("Team Alpha");
        hackathon.aggiungiTeam(team);

        hackathon.rimuoviTeam(team);

        assertFalse(hackathon.getTeam().contains(team));
    }

    @Test
    void rimuoviTeamNonFallisceConTeamNullo() {
        hackathon.rimuoviTeam(null);

        assertTrue(hackathon.getTeam().isEmpty());
    }

    @Test
    void notifySubscribersNotificaTuttiGliIscritti() {
        AtomicInteger notifiche = new AtomicInteger();
        Subscriber subscriber = context -> notifiche.incrementAndGet();
        hackathon.subscribe(subscriber);
        hackathon.subscribe(subscriber);

        hackathon.notifySubscribers();

        assertEquals(1, notifiche.get());
    }

    @Test
    void unsubscribeRimuoveIlSubscriber() {
        AtomicInteger notifiche = new AtomicInteger();
        Subscriber subscriber = context -> notifiche.incrementAndGet();
        hackathon.subscribe(subscriber);
        hackathon.unsubscribe(subscriber);

        hackathon.notifySubscribers();

        assertEquals(0, notifiche.get());
    }

    @Test
    void notifyAggiornamentoStatoNotificaGliIscritti() {
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        hackathon.notifyAggiornamentoStato();

        assertEquals(1, notifiche.get());
    }

    @Test
    void notifyAggiuntaMentoreNotificaGliIscritti() {
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        hackathon.notifyAggiuntaMentore(List.of(mentore));

        assertEquals(1, notifiche.get());
    }

    @Test
    void notifyAggiuntaMentoreNonNotificaConListaVuota() {
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        hackathon.notifyAggiuntaMentore(List.of());

        assertEquals(0, notifiche.get());
    }

    @Test
    void notifyAggiuntaMentoreNonNotificaConListaNull() {
        AtomicInteger notifiche = new AtomicInteger();
        hackathon.subscribe(context -> notifiche.incrementAndGet());

        hackathon.notifyAggiuntaMentore(null);

        assertEquals(0, notifiche.get());
    }
}
