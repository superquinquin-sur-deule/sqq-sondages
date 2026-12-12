package coop.sqq.sondages.resource;

import coop.sqq.sondages.entity.SurveyResponse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
class SurveyResourceTest {

    @BeforeEach
    @Transactional
    void cleanDb() {
        SurveyResponse.deleteAll();
    }

    @Test
    void showSurvey_returnsFormWithAllSections() {
        given()
            .when().get("/")
            .then()
                .statusCode(200)
                .contentType(ContentType.HTML)
                .body(containsString("Préparons l'Agora ensemble"))
                .body(containsString("Vie coopérative"))
                .body(containsString("Achats"))
                .body(containsString("Service"))
                .body(containsString("Communication"))
                .body(containsString("name=\"join_reasons\" value=\"AUTOGESTION\""))
                .body(containsString("name=\"welcome_score\" value=\"10\""))
                .body(containsString("name=\"final_remarks\""));
    }

    @Test
    void submitSurvey_redirectsToThankYouPage() {
        given()
            .contentType(ContentType.URLENC)
            .formParam("join_reasons", "PARTICIPATIF")
            .redirects().follow(false)
        .when()
            .post("/submit")
        .then()
            .statusCode(303)
            .header("Location", containsString("/merci"));
    }

    @Test
    @Transactional
    void submitSurvey_persistsAllAnswers() {
        given()
            .contentType(ContentType.URLENC)
            .formParam("join_reasons", "VIE_COOP")
            .formParam("join_reasons", "ALTERNATIVE_GD")
            .formParam("join_reasons", "LIEN_SOCIAL")
            .formParam("welcome_score", "8")
            .formParam("welcome_comment", "  Super accueil  ")
            .formParam("shopping_share", "PLUS_MOITIE")
            .formParam("elsewhere_products", "PAIN")
            .formParam("elsewhere_products", "SURGELES")
            .formParam("elsewhere_products", "AUTRE")
            .formParam("elsewhere_products_other", "Fleurs")
            .formParam("shopping_levers", "HORAIRES")
            .formParam("shopping_levers", "AUTRE")
            .formParam("shopping_levers_other", "Un rayon vrac")
            .formParam("service_score", "6")
            .formParam("service_supported", "PLUTOT_OUI")
            .formParam("service_tasks_accessible", "NON")
            .formParam("service_improvements", "Plus de formation")
            .formParam("info_channel", "WHATSAPP")
            .formParam("final_remarks", "Merci !")
            .redirects().follow(false)
        .when()
            .post("/submit");

        List<SurveyResponse> responses = SurveyResponse.listAll();
        assertEquals(1, responses.size());

        SurveyResponse r = responses.getFirst();
        // Ordre canonique des options, pas l'ordre d'envoi.
        assertEquals("ALTERNATIVE_GD,VIE_COOP,LIEN_SOCIAL", r.joinReasons);
        assertEquals(8, r.welcomeScore);
        assertEquals("Super accueil", r.welcomeComment);
        assertEquals("PLUS_MOITIE", r.shoppingShare);
        assertEquals("PAIN,SURGELES,AUTRE", r.elsewhereProducts);
        assertEquals("Fleurs", r.elsewhereProductsOther);
        assertEquals("HORAIRES,AUTRE", r.shoppingLevers);
        assertEquals("Un rayon vrac", r.shoppingLeversOther);
        assertEquals(6, r.serviceScore);
        assertEquals("PLUTOT_OUI", r.serviceSupported);
        assertEquals("NON", r.serviceTasksAccessible);
        assertEquals("Plus de formation", r.serviceImprovements);
        assertEquals("WHATSAPP", r.infoChannel);
        assertNull(r.infoChannelOther);
        assertEquals("Merci !", r.finalRemarks);
    }

    @Test
    @Transactional
    void submitSurvey_ignoresInvalidValues() {
        given()
            .contentType(ContentType.URLENC)
            .formParam("join_reasons", "INCONNU")
            .formParam("welcome_score", "42")
            .formParam("service_score", "abc")
            .formParam("shopping_share", "TOUT")
            .formParam("final_remarks", "   ")
            .redirects().follow(false)
        .when()
            .post("/submit");

        SurveyResponse r = SurveyResponse.<SurveyResponse>listAll().getFirst();
        assertEquals("", r.joinReasons);
        assertNull(r.welcomeScore);
        assertNull(r.serviceScore);
        assertNull(r.shoppingShare);
        assertNull(r.finalRemarks);
    }

    @Test
    void showThankYou_returnsConfirmation() {
        given()
            .when().get("/merci")
            .then()
                .statusCode(200)
                .contentType(ContentType.HTML)
                .body(containsString("Merci"));
    }
}
