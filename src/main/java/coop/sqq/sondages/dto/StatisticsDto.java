package coop.sqq.sondages.dto;

import java.util.List;

public record StatisticsDto(long totalResponses, List<Section> sections) {

    /** Une partie du questionnaire (Vie coopérative, Achats…) avec ses résultats. */
    public record Section(String title, List<ScoreStats> scores, List<ChoiceStats> choices, List<TextAnswers> texts) {}

    /** Nombre et pourcentage de répondant·e·s pour une option. */
    public record OptionCount(String label, long count, long percent) {}

    /**
     * Question à choix. {@code percent} est calculé sur le nombre de personnes ayant
     * répondu à la question ({@code answered}) ; pour un choix multiple, le total dépasse 100 %.
     */
    public record ChoiceStats(String title, boolean multiple, long answered, List<OptionCount> options) {}

    /** Note de 1 à 10 : moyenne (ex. "7,4") et répartition. */
    public record ScoreStats(String title, long answered, String average, List<OptionCount> distribution) {}

    /** Réponses libres non vides, les plus récentes d'abord. */
    public record TextAnswers(String title, List<String> answers) {}
}
