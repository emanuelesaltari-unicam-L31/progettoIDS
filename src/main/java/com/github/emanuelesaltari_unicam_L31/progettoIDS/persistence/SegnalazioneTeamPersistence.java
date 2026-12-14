package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SegnalazioneTeamPersistence extends JpaRepository<SegnalazioneTeam, Integer> {

    @Query("select s from SegnalazioneTeam s where s.hackathon.id = ?1 and s.team.id = ?2")
    SegnalazioneTeam ottieniSegnalazioneTeam(int idHackathon, int idTeam);

    @Query("select s from SegnalazioneTeam s where s.hackathon.id = ?1")
    List<SegnalazioneTeam> ottieniSegnalazioni(int idHackathon);

    default void salvaSegnalazione(SegnalazioneTeam segnalazioneTeam) {
        save(segnalazioneTeam);
    }
}
