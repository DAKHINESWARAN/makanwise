package view;

import controller.ReportExporter;
import controller.RewardController;
import model.Reward;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class AnalyticsView extends JFrame {

    private final int userId;
    private final String studentName;
    private final double weeklyBudget;
    private final double dailyLimit;

    private final RewardController rewardController = new RewardController();
    private JFreeChart currentChart;
    private Reward currentReward;
    private Map<LocalDate, Double> dailySpending;

    public AnalyticsView(int userId, String studentName, double weeklyBudget, double dailyLimit) {
        this.userId = userId;
        this.studentName = studentName;
        this.weeklyBudget = weeklyBudget;
        this.dailyLimit = dailyLimit;

        setTitle("MakanWise - Rewards & Analytics");
        setSize(800, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
    }

    private void initUI() {
        currentReward = rewardController.evaluateDailyReward(userId, dailyLimit);
        dailySpending = rewardController.getLast7DaysSpending(userId);

        setLayout(new BorderLayout(10, 10));

        // Top panel: Rewards summary
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));

        JLabel pointsLbl = new JLabel("Points: " + currentReward.getPoints(), SwingConstants.CENTER);
        pointsLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        pointsLbl.setBorder(BorderFactory.createTitledBorder("Reward Points"));

        JLabel streakLbl = new JLabel(currentReward.getStreak() + " day(s)", SwingConstants.CENTER);
        streakLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        streakLbl.setBorder(BorderFactory.createTitledBorder("Current Streak"));

        String lastDateText = currentReward.getLastDate() != null ? currentReward.getLastDate().toString() : "None yet";
        JLabel dateLbl = new JLabel(lastDateText, SwingConstants.CENTER);
        dateLbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        dateLbl.setBorder(BorderFactory.createTitledBorder("Last Rewarded"));

        topPanel.add(pointsLbl);
        topPanel.add(streakLbl);
        topPanel.add(dateLbl);
        add(topPanel, BorderLayout.NORTH);

        // Center panel: JFreeChart bar chart
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        DateTimeFormatter shortFmt = DateTimeFormatter.ofPattern("dd/MM");
        for (Map.Entry<LocalDate, Double> entry : dailySpending.entrySet()) {
            dataset.addValue(entry.getValue(), "Spending (RM)", entry.getKey().format(shortFmt));
        }

        currentChart = ChartFactory.createBarChart(
                "Spending by Day (Last 7 Days)",
                "Date",
                "Amount (RM)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        ChartPanel chartPanel = new ChartPanel(currentChart);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        add(chartPanel, BorderLayout.CENTER);

        // Bottom panel: Export & Back buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JButton exportBtn = new JButton("Export Weekly Report (PDF)");
        JButton backBtn = new JButton("Back");

        exportBtn.addActionListener(e -> handleExportPdf());
        backBtn.addActionListener(e -> dispose());

        bottomPanel.add(exportBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void handleExportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Weekly Report");
        chooser.setSelectedFile(new File("MakanWise_Weekly_Report.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                ReportExporter.exportWeeklyReport(
                        file, studentName, weeklyBudget, dailyLimit,
                        currentReward, dailySpending, currentChart
                );
                JOptionPane.showMessageDialog(this, "Report saved to:\n" + file.getAbsolutePath(),
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Failed to export PDF: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}