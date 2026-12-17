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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestMapperTest {

    @Mock
    private StaffPersistence staffPersistence;
    @Mock
    private HackathonPersistence hackathonPersistence;

    @Test
    void converteLaRichiestaDiCreazioneHackathonRisolvendoLoStaff() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        Giudice giudice = new Giudice("giudice", "password");
        Mentore mentore = new Mentore("mentore", "password");
        when(staffPersistence.ottieniStaff(1)).thenReturn(organizzatore);
        when(staffPersistence.ottieniStaff(2)).thenReturn(giudice);
        when(staffPersistence.ottieniStaff(3)).thenReturn(mentore);
        LocalDateTime inizio = LocalDateTime.of(2027, 3, 10, 9, 0);
        CreaHackathonRequest request = new CreaHackathonRequest();
        request.setNome("Hackathon Universitario");
        request.setRegolamento("Regolamento ufficiale");
        request.setScadenzaIscrizioni(inizio.minusDays(7));
        request.setDataInizio(inizio);
        request.setDataFine(inizio.plusDays(3));
        request.setLuogo("Camerino");
        request.setPremioDenaro(1500.0);
        request.setDimensioneTeam(4);
        request.setIdOrganizzatore(1);
        request.setIdGiudice(2);
        request.setIdMentori(List.of(3));

        HackathonDTO dto = mapper.toHackathonDTO(request);

        assertEquals("Hackathon Universitario", dto.getNome());
        assertEquals("Regolamento ufficiale", dto.getRegolamento());
        assertEquals(inizio, dto.getDataInizio());
        assertEquals(organizzatore, dto.getOrganizzatore());
        assertEquals(giudice, dto.getGiudice());
        assertEquals(List.of(mentore), dto.getMentori());
    }

    @Test
    void rifiutaUnoStaffCheNonEOrganizzatore() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        when(staffPersistence.ottieniStaff(1)).thenReturn(new Giudice("giudice", "password"));

        assertThrows(IllegalArgumentException.class, () -> mapper.toOrganizzatore(1));
    }

    @Test
    void rifiutaUnMentoreInesistente() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        when(staffPersistence.ottieniStaff(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> mapper.toMentore(99));
    }

    @Test
    void risolveHackathonEStaffPerId() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        Hackathon hackathon = new Hackathon();
        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        when(hackathonPersistence.ottieniHackathon(5)).thenReturn(hackathon);
        when(staffPersistence.ottieniStaff(7)).thenReturn(organizzatore);

        assertEquals(hackathon, mapper.toHackathon(5));
        assertEquals(organizzatore, mapper.toStaff(7));
    }

    @Test
    void rifiutaHackathonInesistente() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        when(hackathonPersistence.ottieniHackathon(5)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> mapper.toHackathon(5));
    }

    @Test
    void rifiutaStaffInesistente() {
        RestMapper mapper = new RestMapper(staffPersistence, hackathonPersistence);
        when(staffPersistence.ottieniStaff(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> mapper.toStaff(99));
    }
}
