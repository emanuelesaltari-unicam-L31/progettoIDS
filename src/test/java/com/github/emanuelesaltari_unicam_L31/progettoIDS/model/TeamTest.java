package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeamTest {

    @Test
    void notifyRimozioneNotificaGliIscrittiConIlContestoCorretto() {
        Team team = new Team("Team Alpha");
        Hackathon hackathon = new Hackathon();
        AtomicInteger notifiche = new AtomicInteger();
        AtomicReference<Hackathon> contesto = new AtomicReference<>();
        team.subscribe(context -> {
            notifiche.incrementAndGet();
            contesto.set(context);
        });

        team.notifyRimozione(hackathon);

        assertEquals(1, notifiche.get());
        assertEquals(hackathon, contesto.get());
    }

    @Test
    void notifyRimozioneSenzaIscrittiNonGeneraErrori() {
        Team team = new Team("Team Alpha");
        team.notifyRimozione(new Hackathon());

        assertEquals(0, team.getProposteCall().size());
    }
}
