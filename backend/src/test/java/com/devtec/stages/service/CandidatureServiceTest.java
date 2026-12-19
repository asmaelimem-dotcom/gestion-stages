package com.devtec.stages.service;

import com.devtec.stages.dto.CandidatureDtos.CandidatureInput;
import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.Stagiaire;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static com.devtec.stages.DonneesDeTest.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires (Mockito) du dépôt et de la décision sur une candidature. */
@ExtendWith(MockitoExtension.class)
@DisplayName("CandidatureService — dépôt, délai, doublons, acceptation")
class CandidatureServiceTest {

    @Mock private CandidatureRepository candidatureRepository;
    @Mock private ProjetStageRepository projetRepository;
    @Mock private CompetenceRepository competenceRepository;
    @Mock private NiveauEtudesRepository niveauRepository;
    @Mock private StagiaireRepository stagiaireRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private ConventionStageRepository conventionRepository;
    @Mock private MailService mailService;
    @Mock private EntityMapper mapper;

    private CandidatureService service;
    private ProjetStage projet; // date limite : 15/05/2026

    private CandidatureService serviceAuJour(LocalDate jour) {
        Clock clock = Clock.fixed(jour.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        GestionStagesService gestion = new GestionStagesService(candidatureRepository, conventionRepository, clock);
        return new CandidatureService(candidatureRepository, projetRepository, competenceRepository, niveauRepository,
                stagiaireRepository, utilisateurRepository, conventionRepository, gestion, mailService, mapper);
    }

    private static CandidatureInput formulaire() {
        return new CandidatureInput("Ben Amor", "Sirine", "Sfax", "sirine@mail.com", "+216 55 000 008",
                Niveau.MASTERE, List.of(1L, 3L, 1L), "CV.pdf", 100L);
    }

    @BeforeEach
    void preparer() {
        projet = projetReference();
        service = serviceAuJour(LocalDate.of(2026, 5, 1));
    }

    @Test
    @DisplayName("CT-37 : dépôt avant la date limite → candidature EN_ATTENTE enregistrée (doublons de compétences retirés)")
    void depotAvantDateLimite() {
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        when(candidatureRepository.existsByEmailIgnoreCaseAndProjetId("sirine@mail.com", 100L)).thenReturn(false);
        when(niveauRepository.findByNiveau(Niveau.MASTERE)).thenReturn(Optional.of(niveau(Niveau.MASTERE)));
        when(competenceRepository.findById(1L)).thenReturn(Optional.of(JAVA));
        when(competenceRepository.findById(3L)).thenReturn(Optional.of(SQL));
        when(candidatureRepository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));

        service.soumettre(formulaire());

        ArgumentCaptor<Candidature> captor = ArgumentCaptor.forClass(Candidature.class);
        verify(candidatureRepository).save(captor.capture());
        Candidature enregistree = captor.getValue();
        assertEquals(StatutCandidature.EN_ATTENTE, enregistree.getStatut());
        assertEquals(LocalDate.of(2026, 5, 1), enregistree.getDateCandidature());
        assertEquals(2, enregistree.getCompetences().size(), "la compétence 1 envoyée deux fois ne doit être gardée qu'une fois");
    }

    @Test
    @DisplayName("CT-38 : dépôt après la date limite → refusé")
    void depotApresDateLimite() {
        service = serviceAuJour(LocalDate.of(2026, 5, 16));
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        RegleMetierException ex = assertThrows(RegleMetierException.class, () -> service.soumettre(formulaire()));
        assertEquals("La date limite de candidature est dépassée.", ex.getMessage());
        verify(candidatureRepository, never()).save(any());
    }

    @Test
    @DisplayName("CT-39 : dépôt le jour même de la date limite → accepté")
    void depotLeJourMeme() {
        service = serviceAuJour(LocalDate.of(2026, 5, 15));
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        when(niveauRepository.findByNiveau(Niveau.MASTERE)).thenReturn(Optional.of(niveau(Niveau.MASTERE)));
        when(competenceRepository.findById(anyLong())).thenReturn(Optional.of(JAVA));
        when(candidatureRepository.save(any(Candidature.class))).thenAnswer(inv -> inv.getArgument(0));
        assertDoesNotThrow(() -> service.soumettre(formulaire()));
    }

    @Test
    @DisplayName("CT-40 : même e-mail déjà candidat au même projet → conflit (doublon)")
    void doublonRefuse() {
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        when(candidatureRepository.existsByEmailIgnoreCaseAndProjetId("sirine@mail.com", 100L)).thenReturn(true);
        RegleMetierException ex = assertThrows(RegleMetierException.class, () -> service.soumettre(formulaire()));
        assertTrue(ex.isConflit());
    }

    @Test
    @DisplayName("CT-41 : projet non publié → candidature refusée")
    void projetNonPublie() {
        projet.setPublie(false);
        when(projetRepository.findById(100L)).thenReturn(Optional.of(projet));
        assertThrows(RegleMetierException.class, () -> service.soumettre(formulaire()));
    }

    @Test
    @DisplayName("CT-42 : accepter → statut ACCEPTEE, stagiaire créé, e-mail envoyé")
    void accepterCandidature() {
        Candidature c = candidature(8L, "Sirine", Niveau.MASTERE, projet, LocalDate.of(2026, 5, 2), JAVA);
        when(candidatureRepository.findById(8L)).thenReturn(Optional.of(c));
        when(stagiaireRepository.findByCandidatureId(8L)).thenReturn(Optional.empty());
        when(stagiaireRepository.findFirstByEmailIgnoreCase(c.getEmail())).thenReturn(Optional.empty());

        service.accepterCandidature(8L);

        assertEquals(StatutCandidature.ACCEPTEE, c.getStatut());
        ArgumentCaptor<Stagiaire> captor = ArgumentCaptor.forClass(Stagiaire.class);
        verify(stagiaireRepository).save(captor.capture());
        assertSame(c, captor.getValue().getCandidature());
        verify(mailService).envoyerAcceptation(c.getEmail(), "Sirine", projet.getTitre());
    }

    @Test
    @DisplayName("CT-43 : une candidature déjà traitée ne peut pas être refusée")
    void dejaTraitee() {
        Candidature c = candidature(2L, "Mehdi", Niveau.INGENIEUR, projet, LocalDate.of(2026, 5, 2), JAVA);
        c.setStatut(StatutCandidature.ACCEPTEE);
        when(candidatureRepository.findById(2L)).thenReturn(Optional.of(c));
        assertThrows(RegleMetierException.class, () -> service.refuserCandidature(2L));
        verifyNoInteractions(mailService);
    }
}
