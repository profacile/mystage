package be.smc.education.mystage.service;

import be.smc.education.mystage.application.matching.MatchScoreCalculator;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MatchScoreCalculatorTest {

    private final MatchScoreCalculator calculator = new MatchScoreCalculator();

    @Test
    @DisplayName("Toutes les compétences + filière en rapport → score élevé")
    void perfectMatch() {
        var result = calculator.score(
                student(List.of("Java", "Spring Boot", "Angular"), "Bachelier en informatique"),
                internship("Développeur Java", "Projet web", "Informatique / IT", List.of("java", "spring boot")));

        assertThat(result.score()).isGreaterThanOrEqualTo(90);
        assertThat(result.matchedSkills()).containsExactly("java", "spring boot");
        assertThat(result.missingSkills()).isEmpty();
        assertThat(result.profileIncomplete()).isFalse();
    }

    @Test
    @DisplayName("Moitié des compétences, sans filière → score moyen et compétences manquantes listées")
    void partialMatch() {
        var result = calculator.score(
                student(List.of("Python"), null),
                internship("Data analyst", "Analyse de données", "Marketing", List.of("Python", "SQL")));

        assertThat(result.score()).isEqualTo(35);
        assertThat(result.missingSkills()).containsExactly("SQL");
    }

    @Test
    @DisplayName("Accents et casse ignorés ; « java » ne correspond pas à « javascript »")
    void normalizationAndWordBoundaries() {
        var accents = calculator.score(student(List.of("Comptabilité"), null),
                internship("Stage", "", null, List.of("comptabilite")));
        assertThat(accents.matchedSkills()).containsExactly("comptabilite");

        var js = calculator.score(student(List.of("Java"), null),
                internship("Stage", "", null, List.of("JavaScript")));
        assertThat(js.matchedSkills()).isEmpty();
        assertThat(js.score()).isZero();
    }

    @Test
    @DisplayName("Profil vide → signalé comme incomplet")
    void emptyProfile() {
        var result = calculator.score(student(List.of(), null),
                internship("Stage", "Java", null, List.of("Java")));

        assertThat(result.profileIncomplete()).isTrue();
        assertThat(result.score()).isZero();
    }

    @Test
    @DisplayName("Sans compétences demandées → compétences de l'étudiant citées dans l'annonce")
    void noRequiredSkills() {
        var result = calculator.score(student(List.of("Excel", "SAP", "Anglais"), null),
                internship("Assistant comptable", "Maîtrise d'Excel et de SAP, anglais courant.", null, List.of()));

        assertThat(result.score()).isEqualTo(70);
    }

    private static Student student(List<String> skills, String fieldOfStudy) {
        return Student.builder().firstName("A").lastName("B").skills(new ArrayList<>(skills)).fieldOfStudy(fieldOfStudy).build();
    }

    private static Internship internship(String title, String description, String sector, List<String> skills) {
        return Internship.builder().title(title).description(description).sector(sector)
                .requiredSkills(new ArrayList<>(skills)).build();
    }
}
