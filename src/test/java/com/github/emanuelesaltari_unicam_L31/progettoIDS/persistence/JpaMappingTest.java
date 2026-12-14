package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class JpaMappingTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private HackathonPersistence hackathonPersistence;

    @Autowired
    private TeamPersistence teamPersistence;

    @Autowired
    private UtentePersistence utentePersistence;

    @Autowired
    private SottomissionePersistence sottomissionePersistence;

    @Autowired
    private InvitoPersistence invitoPersistence;

    @Autowired
    private RichiestaSupportoPersistence richiestaSupportoPersistence;

    @Autowired
    private SegnalazioneTeamPersistence segnalazioneTeamPersistence;

    @Autowired
    private StaffPersistence staffPersistence;

    @Test
    void salvaHackathonConStaffERecuperaLeQuery() {
        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        Giudice giudice = new Giudice("giudice", "password");
        Mentore mentore = new Mentore("mentore", "password");
        entityManager.persist(organizzatore);
        entityManager.persist(giudice);
        entityManager.persist(mentore);

        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathonPersistence.saveAndFlush(hackathon);
        entityManager.clear();

        Hackathon caricato = hackathonPersistence.ottieniHackathon(hackathon.getId());
        assertNotNull(caricato);
        assertEquals("Hackathon Universitario", caricato.getNome());
        assertEquals(1, hackathonPersistence.ottieniHackathon(organizzatore).size());
        assertTrue(hackathonPersistence.isStaffAssegnato(
                hackathon.getId(), organizzatore.getId()));
        assertTrue(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()));
        assertEquals(organizzatore.getId(),
                hackathonPersistence.ottieniOrganizzatore(hackathon.getId()).getId());
    }

    @Test
    void salvaTeamConLeaderEMember() {
        Utente utente = new Utente("Mario", "Rossi",
                LocalDateTime.of(2000, 1, 1, 0, 0), "mario.rossi@test.it", "password");
        utentePersistence.saveAndFlush(utente);

        Team team = new Team("Team Alpha");
        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(utente);
        leader.compila(utente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
        teamPersistence.saveAndFlush(team);
        entityManager.clear();

        Team caricato = teamPersistence.ottieniTeam(team.getId());
        assertNotNull(caricato);
        assertEquals("Team Alpha", caricato.getNome());
        assertEquals(1, caricato.getMembers().size());
        assertTrue(caricato.getLeader().isLeader());

        TeamMember member = teamPersistence.ottieniTeamMemberByUtente(utente.getId());
        assertNotNull(member);
        assertEquals(team.getId(), member.getTeam().getId());
    }

    @Test
    void partecipazioneTeamHackathonERecuperabile() {
        Team team = salvaTeam("Team Alpha");
        Hackathon hackathon = salvaHackathon("Hackathon Universitario");
        hackathon.aggiungiTeam(team);
        hackathonPersistence.saveAndFlush(hackathon);
        entityManager.clear();

        Team partecipante = teamPersistence.ottieniTeamPartecipante(
                team.getId(), hackathon.getId());

        assertNotNull(partecipante);
        assertEquals(team.getId(), partecipante.getId());
        assertTrue(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId()));
    }

    @Test
    void invitoSalvatoRecuperatoECancellato() {
        Utente utente = salvaUtente("invito@test.it");
        Team team = salvaTeam("Team Invito");
        Invito invito = new Invito();
        invito.compila(team, utente);
        invitoPersistence.salvaInvito(invito);
        entityManager.flush();

        assertNotNull(invito.getId());
        assertEquals(1, invitoPersistence.ottieniInvitiByUtente(utente.getId()).size());
        assertNotNull(invitoPersistence.ottieniInvito(invito.getId()));

        invitoPersistence.delete(invito);
        entityManager.flush();
        assertTrue(invitoPersistence.ottieniInvitiByUtente(utente.getId()).isEmpty());
    }

    @Test
    void sottomissioneSalvataRecuperataEAggiornata() {
        Team team = salvaTeam("Team Sottomissione");
        Hackathon hackathon = salvaHackathon("Hackathon Sottomissione");
        Sottomissione sottomissione = new Sottomissione();
        sottomissione.compila("Progetto Alpha", team, hackathon);
        sottomissionePersistence.salvaSottomissione(sottomissione);
        entityManager.flush();

        assertEquals(1, sottomissionePersistence.ottieniSottomissioni(
                hackathon.getId()).size());
        assertNotNull(sottomissionePersistence.ottieniSottomissioneByTeamHackathon(
                team.getId(), hackathon.getId()));

        sottomissione.impostaDati("Progetto Alpha aggiornato");
        sottomissionePersistence.aggiornaSottomissione(sottomissione);
        entityManager.flush();

        assertEquals("Progetto Alpha aggiornato",
                sottomissionePersistence.ottieniSottomissione(sottomissione.getId()).getDati());
    }

    @Test
    void eliminaSottomissioniByTeamHackathonRimuoveSoloQuelleCorrispondenti() {
        Team team = salvaTeam("Team Sottomissione");
        Team altroTeam = salvaTeam("Altro Team");
        Hackathon hackathon = salvaHackathon("Hackathon Sottomissione");
        Sottomissione daEliminare = new Sottomissione("Da eliminare", team, hackathon);
        Sottomissione daMantenere = new Sottomissione("Da mantenere", altroTeam, hackathon);
        sottomissionePersistence.salvaSottomissione(daEliminare);
        sottomissionePersistence.salvaSottomissione(daMantenere);
        entityManager.flush();

        sottomissionePersistence.eliminaSottomissioniByTeamHackathon(
                team.getId(), hackathon.getId());
        entityManager.flush();
        entityManager.clear();

        assertTrue(sottomissionePersistence.ottieniSottomissioni(hackathon.getId()).size() == 1);
        assertEquals("Da mantenere",
                sottomissionePersistence.ottieniSottomissioni(hackathon.getId()).get(0).getDati());
    }

    @Test
    void ottieniTuttiHackathonRestituisceGliHackathonSalvati() {
        salvaHackathon("Hackathon Universitario");
        salvaHackathon("Altro Hackathon");

        assertEquals(2, hackathonPersistence.ottieniTuttiHackathon().size());
    }

    @Test
    void richiestaSupportoSalvataERecuperata() {
        Team team = salvaTeam("Team Supporto");
        Hackathon hackathon = salvaHackathon("Hackathon Supporto");
        Mentore mentore = new Mentore("mentore", "password");
        entityManager.persist(mentore);
        Utente utente = salvaUtente("mittente@test.it");
        TeamMember mittente = new TeamMember();
        mittente.setUtenteRiferito(utente);
        mittente.compila(utente.getId(), false);
        entityManager.persist(mittente);
        RichiestaSupporto richiesta = new RichiestaSupporto();
        richiesta.compila("Serve aiuto", team, hackathon, mittente);
        richiesta.setMentore(mentore);
        richiesta.setCallAccettata(true);
        richiestaSupportoPersistence.salvaRichiestaSupporto(richiesta);
        entityManager.flush();

        assertEquals(1, richiestaSupportoPersistence.ottieniRichiesteSupporto(
                hackathon.getId()).size());
        RichiestaSupporto caricata = richiestaSupportoPersistence
                .ottieniRichiestaSupporto(richiesta.getId());
        assertEquals("Serve aiuto", caricata.getMessaggio());
        assertEquals(mentore.getId(), caricata.getMentore().getId());
        assertEquals(mittente.getId(), caricata.getMittente().getId());
        assertTrue(caricata.isCallAccettata());
    }

    @Test
    void segnalazioneTeamSalvataERecuperata() {
        Team team = salvaTeam("Team Segnalato");
        Hackathon hackathon = salvaHackathon("Hackathon Segnalazione");
        SegnalazioneTeam segnalazione = new SegnalazioneTeam(team, hackathon);
        segnalazione.compilaSegnalazione(hackathon.getId(), team.getId(), "Violazione");
        segnalazioneTeamPersistence.salvaSegnalazione(segnalazione);
        entityManager.flush();

        SegnalazioneTeam caricata = segnalazioneTeamPersistence.ottieniSegnalazioneTeam(
                hackathon.getId(), team.getId());
        assertNotNull(caricata);
        assertEquals("Violazione", caricata.getMotivazione());
        assertEquals(1, segnalazioneTeamPersistence.ottieniSegnalazioni(
                hackathon.getId()).size());
    }

    @Test
    void staffPersistenceSalvaERecuperaISottotipi() {
        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        Giudice giudice = new Giudice("giudice", "password");
        Mentore mentore = new Mentore("mentore", "password");
        staffPersistence.saveAllAndFlush(List.of(organizzatore, giudice, mentore));

        Staff caricato = staffPersistence.ottieniStaff(organizzatore.getId());

        assertNotNull(caricato);
        assertTrue(caricato instanceof Organizzatore);
        assertEquals(3, staffPersistence.count());
    }

    private Utente salvaUtente(String email) {
        Utente utente = new Utente("Mario", "Rossi",
                LocalDateTime.of(2000, 1, 1, 0, 0), email, "password");
        return utentePersistence.saveAndFlush(utente);
    }

    private Team salvaTeam(String nome) {
        return teamPersistence.saveAndFlush(new Team(nome));
    }

    private Hackathon salvaHackathon(String nome) {
        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome(nome);
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaScadenzaIscrizioni(LocalDateTime.now().plusDays(1));
        hackathon.impostaInizioFine(
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        return hackathonPersistence.saveAndFlush(hackathon);
    }
}
