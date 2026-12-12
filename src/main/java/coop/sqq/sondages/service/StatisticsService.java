package coop.sqq.sondages.service;

import coop.sqq.sondages.dto.StatisticsDto;
import coop.sqq.sondages.dto.StatisticsDto.*;
import coop.sqq.sondages.dto.SurveyConstants.Option;
import coop.sqq.sondages.entity.SurveyResponse;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.function.Function;

import static coop.sqq.sondages.dto.SurveyConstants.*;

@ApplicationScoped
public class StatisticsService {

    public StatisticsDto computeStatistics() {
        List<SurveyResponse> rs = SurveyResponse.listAll(Sort.descending("submittedAt"));

        List<Section> sections = List.of(
                new Section("Vie coopérative",
                        List.of(score(rs, Q_WELCOME_SCORE, r -> r.welcomeScore)),
                        List.of(choice(rs, Q_JOIN_REASONS, JOIN_REASONS, true, r -> r.joinReasons)),
                        List.of(texts(rs, Q_WELCOME_COMMENT, r -> r.welcomeComment))),
                new Section("Achats",
                        List.of(),
                        List.of(
                                choice(rs, Q_SHOPPING_SHARE, SHOPPING_SHARES, false, r -> r.shoppingShare),
                                choice(rs, Q_ELSEWHERE_PRODUCTS, ELSEWHERE_PRODUCTS, true, r -> r.elsewhereProducts),
                                choice(rs, Q_SHOPPING_LEVERS, SHOPPING_LEVERS, true, r -> r.shoppingLevers)),
                        List.of(
                                texts(rs, Q_ELSEWHERE_PRODUCTS_OTHER, r -> r.elsewhereProductsOther),
                                texts(rs, Q_SHOPPING_LEVERS_OTHER, r -> r.shoppingLeversOther))),
                new Section("Service",
                        List.of(score(rs, Q_SERVICE_SCORE, r -> r.serviceScore)),
                        List.of(
                                choice(rs, Q_SERVICE_SUPPORTED, AGREEMENT, false, r -> r.serviceSupported),
                                choice(rs, Q_SERVICE_TASKS_ACCESSIBLE, AGREEMENT, false, r -> r.serviceTasksAccessible)),
                        List.of(texts(rs, Q_SERVICE_IMPROVEMENTS, r -> r.serviceImprovements))),
                new Section("Communication",
                        List.of(),
                        List.of(choice(rs, Q_INFO_CHANNEL, INFO_CHANNELS, false, r -> r.infoChannel)),
                        List.of(texts(rs, Q_INFO_CHANNEL_OTHER, r -> r.infoChannelOther))),
                new Section("Remarques libres",
                        List.of(),
                        List.of(),
                        List.of(texts(rs, Q_FINAL_REMARKS, r -> r.finalRemarks)))
        );

        return new StatisticsDto(rs.size(), sections);
    }

    /** Une question à choix (simple ou multiple, valeur stockée en CSV de clés). */
    private static ChoiceStats choice(List<SurveyResponse> rs, String title, List<Option> options,
                                      boolean multiple, Function<SurveyResponse, String> getter) {
        Map<String, Long> counts = new LinkedHashMap<>();
        options.forEach(o -> counts.put(o.key(), 0L));
        long answered = 0;
        for (SurveyResponse r : rs) {
            String value = getter.apply(r);
            if (value == null || value.isBlank()) {
                continue;
            }
            answered++;
            for (String key : value.split(",")) {
                counts.computeIfPresent(key.trim(), (k, c) -> c + 1); // ignore les clés supprimées
            }
        }
        long base = answered;
        List<OptionCount> result = options.stream()
                .map(o -> new OptionCount(o.label(), counts.get(o.key()), percent(counts.get(o.key()), base)))
                .toList();
        return new ChoiceStats(title, multiple, answered, result);
    }

    private static ScoreStats score(List<SurveyResponse> rs, String title, Function<SurveyResponse, Integer> getter) {
        long[] counts = new long[SCORE_MAX + 1];
        long answered = 0;
        long sum = 0;
        for (SurveyResponse r : rs) {
            Integer s = getter.apply(r);
            if (s != null && s >= SCORE_MIN && s <= SCORE_MAX) {
                counts[s]++;
                answered++;
                sum += s;
            }
        }
        long base = answered;
        List<OptionCount> distribution = SCORES.stream()
                .map(s -> new OptionCount(String.valueOf(s), counts[s], percent(counts[s], base)))
                .toList();
        String average = answered > 0
                ? String.format(Locale.FRANCE, "%.1f", (double) sum / answered)
                : "–";
        return new ScoreStats(title, answered, average, distribution);
    }

    private static TextAnswers texts(List<SurveyResponse> rs, String title, Function<SurveyResponse, String> getter) {
        List<String> answers = rs.stream()
                .map(getter)
                .filter(t -> t != null && !t.isBlank())
                .toList();
        return new TextAnswers(title, answers);
    }

    private static long percent(long count, long base) {
        return base > 0 ? Math.round(count * 100.0 / base) : 0;
    }
}
