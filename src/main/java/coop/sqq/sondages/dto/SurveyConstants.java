package coop.sqq.sondages.dto;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Questionnaire de préparation de la première Agora (janvier 2027).
 * Les clés d'options sont stockées en base : ne jamais réutiliser une clé
 * pour une autre réponse une fois des données en prod. Les libellés, eux,
 * peuvent être modifiés librement.
 */
public final class SurveyConstants {

    private SurveyConstants() {}

    /** Une réponse proposée : clé stockée en base + libellé affiché. */
    public record Option(String key, String label) {}

    /** Clé de l'option « Autre », qui ouvre un champ libre. */
    public static final String OTHER = "AUTRE";

    // --- Noms des champs du formulaire ---------------------------------------------------
    public static final String F_JOIN_REASONS = "join_reasons";
    public static final String F_WELCOME_SCORE = "welcome_score";
    public static final String F_WELCOME_COMMENT = "welcome_comment";
    public static final String F_SHOPPING_SHARE = "shopping_share";
    public static final String F_ELSEWHERE_PRODUCTS = "elsewhere_products";
    public static final String F_ELSEWHERE_PRODUCTS_OTHER = "elsewhere_products_other";
    public static final String F_SHOPPING_LEVERS = "shopping_levers";
    public static final String F_SHOPPING_LEVERS_OTHER = "shopping_levers_other";
    public static final String F_SERVICE_SCORE = "service_score";
    public static final String F_SERVICE_SUPPORTED = "service_supported";
    public static final String F_SERVICE_TASKS_ACCESSIBLE = "service_tasks_accessible";
    public static final String F_SERVICE_IMPROVEMENTS = "service_improvements";
    public static final String F_INFO_CHANNEL = "info_channel";
    public static final String F_INFO_CHANNEL_OTHER = "info_channel_other";
    public static final String F_FINAL_REMARKS = "final_remarks";

    // --- Libellés des questions (formulaire, stats, export) ------------------------------
    public static final String Q_JOIN_REASONS = "Pourquoi avoir rejoint la coop ?";
    public static final String Q_WELCOME_SCORE = "Je me sens le/la bienvenu·e chez SQQ";
    public static final String Q_WELCOME_COMMENT = "Remarques sur l'accueil";
    public static final String Q_SHOPPING_SHARE = "Quelle part de tes courses alimentaires fais-tu chez SQQ aujourd'hui ?";
    public static final String Q_ELSEWHERE_PRODUCTS = "Pour quels produits vas-tu le plus souvent ailleurs ?";
    public static final String Q_ELSEWHERE_PRODUCTS_OTHER = "Produits achetés ailleurs : autre";
    public static final String Q_SHOPPING_LEVERS = "Qu'est-ce qui ferait que tu ferais plus ou moins tes courses chez SQQ ?";
    public static final String Q_SHOPPING_LEVERS_OTHER = "Courses : autres / remarques";
    public static final String Q_SERVICE_SCORE = "Ma satisfaction concernant le service";
    public static final String Q_SERVICE_SUPPORTED = "Je me sens accompagné·e lors de mon créneau";
    public static final String Q_SERVICE_TASKS_ACCESSIBLE = "Les tâches sont accessibles";
    public static final String Q_SERVICE_IMPROVEMENTS = "Quelles améliorations ? Un point bloquant pour faire mon service ?";
    public static final String Q_INFO_CHANNEL = "Quel est le canal d'info le plus pertinent pour toi ?";
    public static final String Q_INFO_CHANNEL_OTHER = "Canal d'info : autre";
    public static final String Q_FINAL_REMARKS = "Remarques libres";

    // --- Options ---------------------------------------------------------------------------
    public static final List<Option> JOIN_REASONS = List.of(
            new Option("ALTERNATIVE_GD", "L'alternative à la grande distribution"),
            new Option("PARTICIPATIF", "Le côté participatif"),
            new Option("AUTOGESTION", "L'autogestion"),
            new Option("MARGES", "Le fait de connaître les marges et savoir ce qui en est fait"),
            new Option("GAMME", "La gamme de produits"),
            new Option("PRIX", "Le prix des produits"),
            new Option("LOCAL", "Des produits locaux et une juste rémunération des producteur·ices"),
            new Option("VIE_COOP", "La vie coopérative"),
            new Option("LIEN_SOCIAL", "Le lien social")
    );

    public static final List<Option> SHOPPING_SHARES = List.of(
            new Option("PRESQUE_TOUT", "Presque tout"),
            new Option("PLUS_MOITIE", "Plus de la moitié"),
            new Option("QUART_MOITIE", "Entre un quart et la moitié"),
            new Option("MOINS_QUART", "Moins d'un quart"),
            new Option("PRESQUE_RIEN", "Presque rien")
    );

    public static final List<Option> ELSEWHERE_PRODUCTS = List.of(
            new Option("FRUITS_LEGUMES", "Fruits & légumes"),
            new Option("VIANDE_POISSON", "Viande / poisson"),
            new Option("LAITIERS_FROMAGE", "Produits laitiers / fromage"),
            new Option("PAIN", "Pain"),
            new Option("EPICERIE", "Épicerie"),
            new Option("BOISSONS", "Boissons"),
            new Option("HYGIENE_ENTRETIEN", "Hygiène / entretien"),
            new Option("BEBE", "Produits bébé"),
            new Option("SURGELES", "Surgelés"),
            new Option("MARQUES", "Marques spécifiques"),
            new Option(OTHER, "Autre"),
            new Option("AUCUN", "Aucun, je fais (presque) tout chez SQQ")
    );

    public static final List<Option> SHOPPING_LEVERS = List.of(
            new Option("PRIX", "Des prix plus attractifs"),
            new Option("RAYONS", "De nouveaux rayons"),
            new Option("HORAIRES", "Des horaires plus étendus"),
            new Option(OTHER, "Autre")
    );

    public static final List<Option> AGREEMENT = List.of(
            new Option("OUI", "Oui"),
            new Option("PLUTOT_OUI", "Plutôt oui"),
            new Option("PLUTOT_NON", "Plutôt non"),
            new Option("NON", "Non")
    );

    public static final List<Option> INFO_CHANNELS = List.of(
            new Option("ECHO_BATEAU", "L'Écho du bateau"),
            new Option("WHATSAPP", "Annonces WhatsApp"),
            new Option("AFFICHAGE", "Affichage magasin"),
            new Option(OTHER, "Autre")
    );

    /** Notes possibles (1 à 10). */
    public static final int SCORE_MIN = 1;
    public static final int SCORE_MAX = 10;
    public static final List<Integer> SCORES = IntStream.rangeClosed(SCORE_MIN, SCORE_MAX).boxed().toList();

    /** Libellé d'une clé d'option ; la clé brute si elle n'existe plus. */
    public static String labelOf(List<Option> options, String key) {
        return findOption(options, key).map(Option::label).orElse(key);
    }

    public static Optional<Option> findOption(List<Option> options, String key) {
        if (key == null) {
            return Optional.empty();
        }
        return options.stream().filter(o -> o.key().equals(key)).findFirst();
    }
}
