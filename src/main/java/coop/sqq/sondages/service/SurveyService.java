package coop.sqq.sondages.service;

import coop.sqq.sondages.dto.SurveyConstants;
import coop.sqq.sondages.dto.SurveyConstants.Option;
import coop.sqq.sondages.entity.SurveyResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.LocalDateTime;
import java.util.List;
import java.util.StringJoiner;

import static coop.sqq.sondages.dto.SurveyConstants.*;

@ApplicationScoped
public class SurveyService {

    /** Longueur max d'un champ libre, pour éviter les abus. */
    static final int MAX_TEXT_LENGTH = 5000;

    @Transactional
    public void submitSurvey(MultivaluedMap<String, String> formData) {
        SurveyResponse r = new SurveyResponse();
        r.submittedAt = LocalDateTime.now();

        r.joinReasons = multiChoice(formData, F_JOIN_REASONS, JOIN_REASONS);
        r.welcomeScore = score(formData, F_WELCOME_SCORE);
        r.welcomeComment = text(formData, F_WELCOME_COMMENT);

        r.shoppingShare = singleChoice(formData, F_SHOPPING_SHARE, SHOPPING_SHARES);
        r.elsewhereProducts = multiChoice(formData, F_ELSEWHERE_PRODUCTS, ELSEWHERE_PRODUCTS);
        r.elsewhereProductsOther = text(formData, F_ELSEWHERE_PRODUCTS_OTHER);
        r.shoppingLevers = multiChoice(formData, F_SHOPPING_LEVERS, SHOPPING_LEVERS);
        r.shoppingLeversOther = text(formData, F_SHOPPING_LEVERS_OTHER);

        r.serviceScore = score(formData, F_SERVICE_SCORE);
        r.serviceSupported = singleChoice(formData, F_SERVICE_SUPPORTED, AGREEMENT);
        r.serviceTasksAccessible = singleChoice(formData, F_SERVICE_TASKS_ACCESSIBLE, AGREEMENT);
        r.serviceImprovements = text(formData, F_SERVICE_IMPROVEMENTS);

        r.infoChannel = singleChoice(formData, F_INFO_CHANNEL, INFO_CHANNELS);
        r.infoChannelOther = text(formData, F_INFO_CHANNEL_OTHER);

        r.finalRemarks = text(formData, F_FINAL_REMARKS);

        r.persist();
    }

    /** Clés cochées et valides, dans l'ordre canonique des options ; "" si rien. */
    private static String multiChoice(MultivaluedMap<String, String> form, String field, List<Option> options) {
        List<String> values = form.get(field);
        StringJoiner joiner = new StringJoiner(",");
        if (values != null) {
            for (Option o : options) {
                if (values.contains(o.key())) {
                    joiner.add(o.key());
                }
            }
        }
        return joiner.toString();
    }

    private static String singleChoice(MultivaluedMap<String, String> form, String field, List<Option> options) {
        return SurveyConstants.findOption(options, form.getFirst(field)).map(Option::key).orElse(null);
    }

    private static Integer score(MultivaluedMap<String, String> form, String field) {
        String value = form.getFirst(field);
        if (value == null) {
            return null;
        }
        try {
            int n = Integer.parseInt(value.trim());
            return n >= SCORE_MIN && n <= SCORE_MAX ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String text(MultivaluedMap<String, String> form, String field) {
        String value = form.getFirst(field);
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > MAX_TEXT_LENGTH ? trimmed.substring(0, MAX_TEXT_LENGTH) : trimmed;
    }
}
