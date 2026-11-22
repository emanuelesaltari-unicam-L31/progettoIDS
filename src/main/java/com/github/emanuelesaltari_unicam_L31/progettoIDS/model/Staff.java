package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Staff implements Subscriber {

    private int id;
    private final List<Hackathon> hackathon = new ArrayList<>();
    private final String username;
    private final String password;

    protected Staff(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public void update(Hackathon context) {
        addHackathon(context);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Hackathon> getHackathon() {
        return Collections.unmodifiableList(hackathon);
    }

    public String getUsername() {
        return username;
    }

    void addHackathon(Hackathon hackathon) {
        if (hackathon != null && !this.hackathon.contains(hackathon)) {
            this.hackathon.add(hackathon);
        }
    }
}
