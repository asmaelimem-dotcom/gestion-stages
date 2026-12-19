package com.devtec.stages.mapper;

import com.devtec.stages.dto.CandidatureDtos.CandidatureDto;
import com.devtec.stages.dto.ProjetDtos.ProjetDto;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.entity.AgentRH;
import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.Mentor;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.service.GestionStagesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;

import static com.devtec.stages.DonneesDeTest.*;
import static org.junit.jupiter.api.Assertions.*;

/** Vérifie la conversion entité → JSON attendu par le front (noms de champs, attributs dérivés). */
@DisplayName("EntityMapper — conversion vers les DTO du front")
class EntityMapperTest {

    private EntityMapper mapper;

    @BeforeEach
    void preparer() {
        mapper = new EntityMapper(new GestionStagesService(null, null, Clock.systemDefaultZone()));
    }

    @Test
    @DisplayName("CT-50 : /score est calculé à la conversion (attribut dérivé, non stocké)")
    void scoreDerive() {
        ProjetStage p = projetReference();
        Candidature c = candidature(1L, "Amira", Niveau.MASTERE, p, LocalDate.of(2026, 5, 1), JAVA, SQL);
        CandidatureDto dto = mapper.toCandidatureDto(c);
        assertEquals(70, dto.score());
        assertEquals("Amira", dto.prenom());
        assertEquals(Niveau.MASTERE, dto.niveauEtudes().niveau());
    }

    @Test
    @DisplayName("CT-51 : projet → durée dérivée, objectifs en liste, mentor avec spécialité")
    void projetVersDto() {
        ProjetStage p = projetReference();
        p.setListeObjectifs(java.util.List.of("Objectif 1", "Objectif 2"));
        Mentor m = new Mentor("Ben Salah", "Karim", "Sfax", "k@devtec.com", "+216 22 100 200", "Mobile");
        m.setId(4L);
        p.setMentor(m);
        ProjetDto dto = mapper.toProjetDto(p);
        assertEquals(4, dto.duree());
        assertEquals(2, dto.objectifs().size());
        assertEquals("Mobile", dto.mentor().specialite());
        assertEquals(3, dto.competencesRequises().size());
    }

    @Test
    @DisplayName("CT-52 : valeurs absentes → null (agent RH sans spécialité, entrée null)")
    void valeursNulles() {
        UtilisateurDto dto = mapper.toUtilisateurDto(new AgentRH("Mejri", "Hela", "Sfax", "rh@devtec.com", null));
        assertNull(dto.specialite());
        assertNull(dto.niveauEtudes());
        assertNull(mapper.toUtilisateurDto(null));
        assertNull(mapper.toConventionDto(null));
    }
}
