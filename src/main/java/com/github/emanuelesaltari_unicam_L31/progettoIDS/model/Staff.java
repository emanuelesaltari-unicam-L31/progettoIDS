package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_staff")
public abstract class Staff implements Subscriber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Transient
    private final List<Hackathon> hackathon = new ArrayList<>();
    private String username;
    private String password;

    protected Staff() {
    }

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
