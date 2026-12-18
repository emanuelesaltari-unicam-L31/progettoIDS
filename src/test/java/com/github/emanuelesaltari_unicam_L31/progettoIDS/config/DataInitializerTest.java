package com.github.emanuelesaltari_unicam_L31.progettoIDS.config;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.StaffPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.UtentePersistence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DataInitializerTest {

    @Autowired
    private StaffPersistence staffPersistence;
    @Autowired
    private UtentePersistence utentePersistence;
    @Autowired
    private TeamPersistence teamPersistence;
    @Autowired
    private HackathonPersistence hackathonPersistence;
    @Autowired
    private RichiestaSupportoPersistence richiestaSupportoPersistence;
    @Autowired
    private SegnalazioneTeamPersistence segnalazioneTeamPersistence;
    @Autowired
    private SottomissionePersistence sottomissionePersistence;
    @Autowired
    private InvitoPersistence invitoPersistence;

    @Test
    void caricaIDatiInizialiPerSwagger() {
        assertEquals(3, staffPersistence.count());
        assertEquals(2, utentePersistence.count());
        assertEquals(1, teamPersistence.count());
        assertEquals(2, hackathonPersistence.count());
        assertEquals(2, richiestaSupportoPersistence.count());
        assertEquals(1, segnalazioneTeamPersistence.count());
        assertEquals(1, sottomissionePersistence.count());
        assertEquals(1, invitoPersistence.count());
        assertTrue(hackathonPersistence.ottieniTuttiHackathon().stream()
                .anyMatch(hackathon -> "Hackathon Universitario".equals(hackathon.getNome())));
    }
}
