package coop.sqq.sondages.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Réponse anonyme au questionnaire Agora. Les champs multi-choix sont des CSV de clés d'options. */
@Entity
@Table(name = "survey_response")
public class SurveyResponse extends PanacheEntity {

    @Column(name = "submitted_at", nullable = false)
    public LocalDateTime submittedAt;

    // Vie coopérative
    @Column(name = "join_reasons", columnDefinition = "TEXT")
    public String joinReasons;

    @Column(name = "welcome_score")
    public Integer welcomeScore;

    @Column(name = "welcome_comment", columnDefinition = "TEXT")
    public String welcomeComment;

    // Achats
    @Column(name = "shopping_share", columnDefinition = "TEXT")
    public String shoppingShare;

    @Column(name = "elsewhere_products", columnDefinition = "TEXT")
    public String elsewhereProducts;

    @Column(name = "elsewhere_products_other", columnDefinition = "TEXT")
    public String elsewhereProductsOther;

    @Column(name = "shopping_levers", columnDefinition = "TEXT")
    public String shoppingLevers;

    @Column(name = "shopping_levers_other", columnDefinition = "TEXT")
    public String shoppingLeversOther;

    // Service
    @Column(name = "service_score")
    public Integer serviceScore;

    @Column(name = "service_supported", columnDefinition = "TEXT")
    public String serviceSupported;

    @Column(name = "service_tasks_accessible", columnDefinition = "TEXT")
    public String serviceTasksAccessible;

    @Column(name = "service_improvements", columnDefinition = "TEXT")
    public String serviceImprovements;

    // Communication
    @Column(name = "info_channel", columnDefinition = "TEXT")
    public String infoChannel;

    @Column(name = "info_channel_other", columnDefinition = "TEXT")
    public String infoChannelOther;

    // Remarques
    @Column(name = "final_remarks", columnDefinition = "TEXT")
    public String finalRemarks;
}
