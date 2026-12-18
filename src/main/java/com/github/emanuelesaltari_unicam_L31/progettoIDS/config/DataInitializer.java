package com.github.emanuelesaltari_unicam_L31.progettoIDS.config;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.SegnalazioneTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.StaffPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.UtentePersistence;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StaffPersistence staffPersistence;
    private final UtentePersistence utentePersistence;
    private final TeamPersistence teamPersistence;
    private final HackathonPersistence hackathonPersistence;
    private final RichiestaSupportoPersistence richiestaSupportoPersistence;
    private final SegnalazioneTeamPersistence segnalazioneTeamPersistence;
    private final SottomissionePersistence sottomissionePersistence;
    private final InvitoPersistence invitoPersistence;

    public DataInitializer(StaffPersistence staffPersistence,
                           UtentePersistence utentePersistence,
                           TeamPersistence teamPersistence,
                           HackathonPersistence hackathonPersistence,
                           RichiestaSupportoPersistence richiestaSupportoPersistence,
                           SegnalazioneTeamPersistence segnalazioneTeamPersistence,
                           SottomissionePersistence sottomissionePersistence,
                           InvitoPersistence invitoPersistence) {
        this.staffPersistence = staffPersistence;
        this.utentePersistence = utentePersistence;
        this.teamPersistence = teamPersistence;
        this.hackathonPersistence = hackathonPersistence;
        this.richiestaSupportoPersistence = richiestaSupportoPersistence;
        this.segnalazioneTeamPersistence = segnalazioneTeamPersistence;
        this.sottomissionePersistence = sottomissionePersistence;
        this.invitoPersistence = invitoPersistence;
    }

    @Override
    public void run(String... args) {
        if (hackathonPersistence.count() > 0) {
            return;
        }

        Organizzatore organizzatore = staffPersistence.save(
                new Organizzatore("organizzatore", "password"));
        Giudice giudice = staffPersistence.save(
                new Giudice("giudice", "password"));
        Mentore mentore = staffPersistence.save(
                new Mentore("mentore", "password"));

        Utente mario = utentePersistence.save(new Utente(
                "Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password"));
        Utente luigi = utentePersistence.save(new Utente(
                "Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password"));

        Team team = new Team("Team Alpha");
        team.setDescrizione("Team di esempio");
        team.setCoordinatePagamento("IT60X0542811101000000123456");
        TeamMember leader = new TeamMember();
        leader.setUtenteRiferito(mario);
        leader.compila(mario.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        teamPersistence.save(team);

        LocalDateTime adesso = LocalDateTime.now();
        Hackathon inCorso = new Hackathon();
        inCorso.impostaNome("Hackathon Universitario");
        inCorso.impostaStato(StatoHackathon.CORSO);
        inCorso.impostaRegole("Regolamento ufficiale");
        inCorso.impostaScadenzaIscrizioni(adesso.plusDays(5));
        inCorso.impostaInizioFine(adesso.minusDays(1), adesso.plusDays(10));
        inCorso.impostaLuogo("Camerino");
        inCorso.impostaPremio(1500.0);
        inCorso.impostaDimensioneTeam(4);
        inCorso.impostaStaff(organizzatore, giudice, List.of(mentore));
        inCorso.aggiungiTeam(team);
        hackathonPersistence.save(inCorso);

        Hackathon inIscrizione = new Hackathon();
        inIscrizione.impostaNome("Hackathon Iscrizioni Aperte");
        inIscrizione.impostaStato(StatoHackathon.ISCRIZIONE);
        inIscrizione.impostaRegole("Regolamento ufficiale");
        inIscrizione.impostaScadenzaIscrizioni(adesso.plusDays(10));
        inIscrizione.impostaInizioFine(adesso.plusDays(12), adesso.plusDays(15));
        inIscrizione.impostaLuogo("Camerino");
        inIscrizione.impostaPremio(1000.0);
        inIscrizione.impostaDimensioneTeam(3);
        inIscrizione.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathonPersistence.save(inIscrizione);

        RichiestaSupporto richiesta = new RichiestaSupporto();
        richiesta.compila("Serve aiuto con l'API", team, inCorso, leader);
        richiestaSupportoPersistence.save(richiesta);

        RichiestaSupporto richiestaConCall = new RichiestaSupporto();
        richiestaConCall.compila("Richiesta con call gia proposta", team, inCorso, leader);
        richiestaConCall.setIdCall("CALL-SEED");
        richiestaConCall.setMentore(mentore);
        richiestaSupportoPersistence.save(richiestaConCall);

        SegnalazioneTeam segnalazione = new SegnalazioneTeam(team, inCorso);
        segnalazione.compilaSegnalazione(
                inCorso.getId(), team.getId(), "Violazione del regolamento");
        segnalazioneTeamPersistence.save(segnalazione);

        Sottomissione sottomissione = new Sottomissione("Progetto Alpha", team, inCorso);
        sottomissionePersistence.save(sottomissione);

        Invito invito = new Invito();
        invito.compila(team, luigi);
        invitoPersistence.save(invito);
    }
}
