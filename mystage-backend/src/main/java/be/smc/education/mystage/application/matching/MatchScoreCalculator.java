package be.smc.education.mystage.application.matching;

import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.infrastructure.persistence.spec.InternshipSpecifications;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Score de compatibilité étudiant / offre, de 0 à 100, volontairement simple et explicable :
 * <ul>
 *   <li>70 pts : compétences demandées que l'étudiant possède ;</li>
 *   <li>20 pts : filière d'études en rapport avec le secteur ou l'intitulé de l'offre ;</li>
 *   <li>10 pts : autres compétences de l'étudiant citées dans l'annonce.</li>
 * </ul>
 * Sans compétences demandées, les 70 pts se basent sur les compétences de l'étudiant citées dans l'annonce.
 */
@Component
public class MatchScoreCalculator {

    private static final Set<String> STOP_WORDS = Set.of(
            "de", "des", "du", "la", "le", "les", "et", "en", "un", "une", "pour", "avec", "dans",
            "bachelier", "bachelor", "master", "licence", "etudes", "etudiant", "stage", "the", "and", "of");

    public MatchScore score(Student student, Internship internship) {
        List<String> studentSkills = normalizedList(student.getSkills());
        List<String> required = internship.getRequiredSkills() == null ? List.of() : internship.getRequiredSkills();
        boolean profileIncomplete = studentSkills.isEmpty() && isBlank(student.getFieldOfStudy());

        String offerText = normalize(String.join(" ",
                Objects.toString(internship.getTitle(), ""),
                Objects.toString(internship.getDescription(), "")));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : required) {
            if (studentSkills.stream().anyMatch(s -> skillMatches(s, normalize(skill)))) {
                matched.add(skill);
            } else {
                missing.add(skill);
            }
        }

        long studentSkillsInText = studentSkills.stream().filter(s -> containsWord(offerText, s)).count();

        double skillsPart;
        if (!required.isEmpty()) {
            skillsPart = 70.0 * matched.size() / required.size();
        } else {
            skillsPart = 70.0 * Math.min(1.0, studentSkillsInText / 3.0);
        }

        double fieldPart = fieldScore(student.getFieldOfStudy(), internship, offerText);

        long extraSkills = studentSkills.stream()
                .filter(s -> required.stream().noneMatch(r -> skillMatches(s, normalize(r))))
                .filter(s -> containsWord(offerText, s))
                .count();
        double bonus = required.isEmpty() ? 0 : 10.0 * Math.min(1.0, extraSkills / 2.0);

        int score = (int) Math.round(Math.min(100, skillsPart + fieldPart + bonus));
        return new MatchScore(score, matched, missing, profileIncomplete);
    }

    private double fieldScore(String fieldOfStudy, Internship internship, String offerText) {
        if (isBlank(fieldOfStudy)) return 0;
        Set<String> fieldTokens = tokens(fieldOfStudy);
        if (fieldTokens.isEmpty()) return 0;

        String sectorText = internship.getSector() == null ? ""
                : normalize(String.join(" ", InternshipSpecifications.sectorAliases(internship.getSector())));
        String titleText = normalize(Objects.toString(internship.getTitle(), ""));

        if (fieldTokens.stream().anyMatch(t -> containsWord(sectorText, t) || containsWord(titleText, t))) return 20;
        if (fieldTokens.stream().anyMatch(t -> containsWord(offerText, t))) return 10;
        return 0;
    }

    /** « angular » correspond à « angular 17 » ; « java » ne correspond pas à « javascript ». */
    static boolean skillMatches(String studentSkill, String requiredSkill) {
        if (studentSkill.isEmpty() || requiredSkill.isEmpty()) return false;
        if (studentSkill.equals(requiredSkill)) return true;
        return (studentSkill.length() >= 3 && containsWord(requiredSkill, studentSkill))
                || (requiredSkill.length() >= 3 && containsWord(studentSkill, requiredSkill));
    }

    static boolean containsWord(String text, String word) {
        if (word.isEmpty()) return false;
        int from = 0;
        while (true) {
            int i = text.indexOf(word, from);
            if (i < 0) return false;
            boolean startOk = i == 0 || !isWordChar(text.charAt(i - 1));
            int end = i + word.length();
            boolean endOk = end == text.length() || !isWordChar(text.charAt(end));
            if (startOk && endOk) return true;
            from = i + 1;
        }
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '+' || c == '#';
    }

    static String normalize(String value) {
        if (value == null) return "";
        String noAccents = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccents.toLowerCase().replaceAll("[^a-z0-9+#.]+", " ").replaceAll("\\s+", " ").trim();
    }

    private static List<String> normalizedList(List<String> values) {
        return values == null ? List.of() : values.stream().map(MatchScoreCalculator::normalize)
                .filter(s -> !s.isEmpty()).distinct().toList();
    }

    private static Set<String> tokens(String value) {
        return Arrays.stream(normalize(value).split(" "))
                .filter(t -> t.length() >= 4 && !STOP_WORDS.contains(t))
                .collect(Collectors.toSet());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public record MatchScore(int score, List<String> matchedSkills, List<String> missingSkills,
                             boolean profileIncomplete) {
    }
}
