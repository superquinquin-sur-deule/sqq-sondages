package coop.sqq.sondages.resource;

import coop.sqq.sondages.dto.SurveyConstants.Option;
import coop.sqq.sondages.entity.SurveyResponse;
import io.quarkus.logging.Log;
import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import static coop.sqq.sondages.dto.SurveyConstants.*;

@Path("/admin/export")
public class ExportResource {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Une colonne de l'export : en-tête + valeur pour une réponse. */
    private record Column(String header, Function<SurveyResponse, Object> value) {}

    private static final List<Column> COLUMNS = List.of(
            new Column("Date réponse", r -> r.submittedAt.format(FMT)),
            new Column(Q_JOIN_REASONS, r -> labels(JOIN_REASONS, r.joinReasons)),
            new Column(Q_WELCOME_SCORE, r -> r.welcomeScore),
            new Column(Q_WELCOME_COMMENT, r -> r.welcomeComment),
            new Column(Q_SHOPPING_SHARE, r -> labels(SHOPPING_SHARES, r.shoppingShare)),
            new Column(Q_ELSEWHERE_PRODUCTS, r -> labels(ELSEWHERE_PRODUCTS, r.elsewhereProducts)),
            new Column(Q_ELSEWHERE_PRODUCTS_OTHER, r -> r.elsewhereProductsOther),
            new Column(Q_SHOPPING_LEVERS, r -> labels(SHOPPING_LEVERS, r.shoppingLevers)),
            new Column(Q_SHOPPING_LEVERS_OTHER, r -> r.shoppingLeversOther),
            new Column(Q_SERVICE_SCORE, r -> r.serviceScore),
            new Column(Q_SERVICE_SUPPORTED, r -> labels(AGREEMENT, r.serviceSupported)),
            new Column(Q_SERVICE_TASKS_ACCESSIBLE, r -> labels(AGREEMENT, r.serviceTasksAccessible)),
            new Column(Q_SERVICE_IMPROVEMENTS, r -> r.serviceImprovements),
            new Column(Q_INFO_CHANNEL, r -> labels(INFO_CHANNELS, r.infoChannel)),
            new Column(Q_INFO_CHANNEL_OTHER, r -> r.infoChannelOther),
            new Column(Q_FINAL_REMARKS, r -> r.finalRemarks)
    );

    @GET
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response exportXlsx(@CookieParam("sqq_admin") String token) throws IOException {
        Log.info("Exporting survey responses");
        if (!AdminResource.isAuthenticated(token)) {
            return Response.seeOther(java.net.URI.create("/admin/login")).build();
        }

        List<SurveyResponse> responses = SurveyResponse.listAll(Sort.ascending("submittedAt"));

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            Sheet sheet = workbook.createSheet("Réponses");

            Row header = sheet.createRow(0);
            for (int col = 0; col < COLUMNS.size(); col++) {
                Cell cell = header.createCell(col);
                cell.setCellValue(COLUMNS.get(col).header());
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (SurveyResponse r : responses) {
                Row row = sheet.createRow(rowNum++);
                for (int col = 0; col < COLUMNS.size(); col++) {
                    Object value = COLUMNS.get(col).value().apply(r);
                    Cell cell = row.createCell(col);
                    if (value instanceof Integer n) {
                        cell.setCellValue(n);
                    } else if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return Response.ok(out.toByteArray(), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .header("Content-Disposition", "attachment; filename=\"sondage-sqq.xlsx\"")
                    .build();
        }
    }

    /** CSV de clés -> libellés séparés par " ; ". */
    private static String labels(List<Option> options, String csv) {
        if (csv == null || csv.isBlank()) {
            return null;
        }
        return Arrays.stream(csv.split(","))
                .map(k -> labelOf(options, k.trim()))
                .collect(Collectors.joining(" ; "));
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GOLD.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);
        return style;
    }
}
