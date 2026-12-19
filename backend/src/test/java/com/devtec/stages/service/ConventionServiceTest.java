package com.devtec.stages.service;

import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ConventionStage;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CandidatureRepository;
import com.devtec.stages.repository.ConventionStageRepository;
import com.devtec.stages.repository.StagiaireRepository;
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

/** Tests unitaires de la génération des conventions. */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConventionService — génération des conventions")
class ConventionServiceTest {

    @Mock private ConventionStageRepository conventionRepository;
    @Mock private CandidatureRepository candidatureRepository;
    @Mock private StagiaireRepository stagiaireRepository;
    @Mock private EntityMapper mapper;

    private ConventionService service;
    private Candidature candidatureAcceptee;

    @BeforeEach
    void preparer() {
        Clock clock = Clock.fixed(LocalDate.of(2026, 5, 20).atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        GestionStagesService gestion = new GestionStagesService(candidatureRepository, conventionRepository, clock);
        service = new ConventionService(conventionRepository, candidatureRepository, stagiaireRepository, gestion, mapper);

        ProjetStage projet = projetReference(); // début le 01/06/2026 → session juin 2026
        candidatureAcceptee = candidature(8L, "Sirine", Niveau.MASTERE, projet, LocalDate.of(2026, 5, 2), JAVA);
        candidatureAcceptee.setStatut(StatutCandidature.ACCEPTEE);
    }

    @Test
    @DisplayName("CT-44 : candidature acceptée, 2 conventions en juin 2026 → convention \"03-6-2026\"")
    void genererTroisiemeConventionDeJuin() {
        when(candidatureRepository.findById(8L)).thenReturn(Optional.of(candidatureAcceptee));
        when(conventionRepository.existsByCandidatureId(8L)).thenReturn(false);
        when(conventionRepository.findByNumeroEndingWith("-6-2026")).thenReturn(List.of(
                new ConventionStage("01-6-2026", LocalDate.of(2026, 5, 10), null),
                new ConventionStage("02-6-2026", LocalDate.of(2026, 5, 12), null)));
        when(conventionRepository.save(any(ConventionStage.class))).thenAnswer(inv -> inv.getArgument(0));

        service.generer(8L);

        ArgumentCaptor<ConventionStage> captor = ArgumentCaptor.forClass(ConventionStage.class);
        verify(conventionRepository).save(captor.capture());
        assertEquals("03-6-2026", captor.getValue().getNumero());
        assertEquals(LocalDate.of(2026, 5, 20), captor.getValue().getDateCreation());
        assertSame(candidatureAcceptee, captor.getValue().getCandidature());
    }

    @Test
    @DisplayName("CT-45 : candidature EN_ATTENTE → génération refusée")
    void candidatureNonAcceptee() {
        candidatureAcceptee.setStatut(StatutCandidature.EN_ATTENTE);
        when(candidatureRepository.findById(8L)).thenReturn(Optional.of(candidatureAcceptee));
        RegleMetierException ex = assertThrows(RegleMetierException.class, () -> service.generer(8L));
        assertFalse(ex.isConflit());
        verify(conventionRepository, never()).save(any());
    }

    @Test
    @DisplayName("CT-46 : convention déjà existante → conflit (pas de doublon)")
    void conventionDejaGeneree() {
        when(candidatureRepository.findById(8L)).thenReturn(Optional.of(candidatureAcceptee));
        when(conventionRepository.existsByCandidatureId(8L)).thenReturn(true);
        RegleMetierException ex = assertThrows(RegleMetierException.class, () -> service.generer(8L));
        assertTrue(ex.isConflit());
    }
}
