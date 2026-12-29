package controller;

import model.Reward;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.jfree.chart.JFreeChart;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ReportExporter {

    public static void exportWeeklyReport(
            File outputFile,
            String studentName,
            double weeklyBudget,
            double dailyLimit,
            Reward reward,
            Map<LocalDate, Double> dailySpending,
            JFreeChart chart
    ) throws IOException {

        double totalSpent = dailySpending.values().stream().mapToDouble(Double::doubleValue).sum();
        double remaining = weeklyBudget - totalSpent;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");

        PDType1Font fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDType1Font fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float y = 780;

                // Title
                cs.beginText();
                cs.setFont(fontBold, 20);
                cs.newLineAtOffset(50, y);
                cs.showText("MakanWise - Weekly Spending & Rewards Report");
                cs.endText();
                y -= 28;

                // Subtitle / Meta
                cs.beginText();
                cs.setFont(fontRegular, 11);
                cs.newLineAtOffset(50, y);
                cs.showText("Student: " + studentName + "   |   Generated: " + LocalDate.now().format(fmt));
                cs.endText();
                y -= 30;

                // Summary
                y = writeLine(cs, fontBold, 13, 50, y, "Summary");
                y = writeLine(cs, fontRegular, 11, 60, y, String.format("Weekly Budget: RM %.2f", weeklyBudget));
                y = writeLine(cs, fontRegular, 11, 60, y, String.format("Daily Limit: RM %.2f", dailyLimit));
                y = writeLine(cs, fontRegular, 11, 60, y, String.format("Total Spent (Last 7 Days): RM %.2f", totalSpent));
                y = writeLine(cs, fontRegular, 11, 60, y, String.format("Remaining Budget: RM %.2f", remaining));
                y = writeLine(cs, fontRegular, 11, 60, y,
                        "Rewards: " + reward.getPoints() + " pts   |   Current Streak: " + reward.getStreak() + " day(s)");
                y -= 20;

                // Daily Breakdown
                y = writeLine(cs, fontBold, 13, 50, y, "Daily Spending Breakdown");
                for (Map.Entry<LocalDate, Double> entry : dailySpending.entrySet()) {
                    String status = entry.getValue() <= dailyLimit ? "Within limit" : "Over limit";
                    String line = String.format("%s   -   RM %.2f   (%s)",
                            entry.getKey().format(fmt), entry.getValue(), status);
                    y = writeLine(cs, fontRegular, 11, 60, y, line);
                }
                y -= 20;

                // Embed JFreeChart bar chart as image
                if (chart != null) {
                    BufferedImage chartImage = chart.createBufferedImage(500, 260);
                    PDImageXObject pdImage = LosslessFactory.createFromImage(doc, chartImage);
                    cs.drawImage(pdImage, 50, y - 260, 495, 257);
                }
            }

            doc.save(outputFile);
        }
    }

    private static float writeLine(PDPageContentStream cs, PDType1Font font, int size,
                                   float x, float y, String text) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y - (size + 7);
    }
}