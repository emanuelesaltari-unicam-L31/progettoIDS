package com.github.emanuelesaltari_unicam_L31.progettoIDS.mapper;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.CreaHackathonRequest;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.StaffPersistence;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RestMapper {

    private final StaffPersistence staffPersistence;
    private final HackathonPersistence hackathonPersistence;

    public RestMapper(StaffPersistence staffPersistence,
                      HackathonPersistence hackathonPersistence) {
        this.staffPersistence = staffPersistence;
        this.hackathonPersistence = hackathonPersistence;
    }

    public HackathonDTO toHackathonDTO(CreaHackathonRequest request) {
        Organizzatore organizzatore = toOrganizzatore(request.getIdOrganizzatore());
        Giudice giudice = toGiudice(request.getIdGiudice());
        List<Mentore> mentori = toMentori(request.getIdMentori());
        return new HackathonDTO(
                request.getNome(),
                request.getRegolamento(),
                request.getScadenzaIscrizioni(),
                request.getDataInizio(),
                request.getDataFine(),
                request.getLuogo(),
                request.getPremioDenaro(),
                request.getDimensioneTeam(),
                organizzatore,
                giudice,
                mentori);
    }

    public Organizzatore toOrganizzatore(int idOrganizzatore) {
        Staff staff = staffPersistence.ottieniStaff(idOrganizzatore);
        if (!(staff instanceof Organizzatore organizzatore)) {
            throw new IllegalArgumentException("Organizzatore non trovato");
        }
        return organizzatore;
    }

    public Giudice toGiudice(int idGiudice) {
        Staff staff = staffPersistence.ottieniStaff(idGiudice);
        if (!(staff instanceof Giudice giudice)) {
            throw new IllegalArgumentException("Giudice non trovato");
        }
        return giudice;
    }

    public Mentore toMentore(int idMentore) {
        Staff staff = staffPersistence.ottieniStaff(idMentore);
        if (!(staff instanceof Mentore mentore)) {
            throw new IllegalArgumentException("Mentore non trovato");
        }
        return mentore;
    }

    public List<Mentore> toMentori(List<Integer> idMentori) {
        if (idMentori == null || idMentori.isEmpty()) {
            return List.of();
        }
        List<Mentore> mentori = new ArrayList<>();
        for (Integer idMentore : idMentori) {
            mentori.add(toMentore(idMentore));
        }
        return mentori;
    }

    public Staff toStaff(int idStaff) {
        Staff staff = staffPersistence.ottieniStaff(idStaff);
        if (staff == null) {
            throw new IllegalArgumentException("Staff non trovato");
        }
        return staff;
    }

    public Hackathon toHackathon(int idHackathon) {
        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        if (hackathon == null) {
            throw new IllegalArgumentException("Hackathon non trovato");
        }
        return hackathon;
    }
}
