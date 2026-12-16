import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import ml.LinearRegression;

public class Dashboard extends JFrame {

    private double[] activeHours = {1, 2, 3, 4, 5};
    private double[] activeScores = {35, 42, 50, 58, 65};

    private final LinearRegression activeModel = new LinearRegression();

    private JTextField hoursInput;
    private JLabel result;
    private ActualVsPredictedChart comparisonChart;
    private ResidualChart residualChart;

    // Advanced ML metrics
    private final JLabel maeValue = new JLabel("--");
    private final JLabel rmseValue = new JLabel("--");
    private final JLabel r2Value = new JLabel("--");
    private final JLabel rowsValue = new JLabel("--");

    private final Color bg = new Color(15, 23, 42);
    private final Color card = new Color(30, 41, 59);
    private final Color cyan = new Color(34, 211, 238);
    private final Color white = Color.WHITE;

    public Dashboard() {
        setTitle("MLTRACE - Analytics Dashboard");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        activeModel.train(activeHours, activeScores);
        updateMetrics();

        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(10, 17, 32));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("MLTRACE");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(cyan);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(45));

        addNav(sidebar, "Overview", () -> {});
        addNav(sidebar, "Dataset Manager", () -> new DatasetViewer());
        addNav(sidebar, "Prediction History", () -> new PredictionHistory());
        addNav(sidebar, "Project Report", this::openReport);

        sidebar.add(Box.createVerticalGlue());

        JLabel engine = new JLabel("● LLVM TOOLS AVAILABLE");
        engine.setForeground(new Color(74, 222, 128));
        engine.setFont(new Font("Arial", Font.BOLD, 11));
        sidebar.add(engine);

        add(sidebar, BorderLayout.WEST);

        // MAIN CONTENT
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(bg);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(white);

        JLabel status = new JLabel("SYSTEM ACTIVE  ●");
        status.setForeground(new Color(74, 222, 128));

        header.add(heading, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        // TOP METRIC CARDS
        JPanel metrics = new JPanel(new GridLayout(1, 3, 15, 0));
        metrics.setOpaque(false);

        metrics.add(createCard("ML ALGORITHM", "Linear Regression", "Training Model"));
        metrics.add(createCard("COMPILER", "LLVM", "Optimization Pipeline"));
        metrics.add(createCard("DATASET SIZE", String.valueOf(activeHours.length), "Training Rows"));

        // LIVE ML METRICS
        JPanel advancedMetrics = new JPanel(new GridLayout(1, 4, 15, 0));
        advancedMetrics.setOpaque(false);
        advancedMetrics.add(createLiveCard("MAE", maeValue, "Mean Absolute Error"));
        advancedMetrics.add(createLiveCard("RMSE", rmseValue, "Root Mean Squared Error"));
        advancedMetrics.add(createLiveCard("R² SCORE", r2Value, "Model Fit"));
        advancedMetrics.add(createLiveCard("ROWS", rowsValue, "Dataset Rows"));

        JPanel metricSection = new JPanel();
        metricSection.setOpaque(false);
        metricSection.setLayout(new BoxLayout(metricSection, BoxLayout.Y_AXIS));
        metricSection.add(metrics);
        metricSection.add(Box.createVerticalStrut(12));
        metricSection.add(advancedMetrics);

        // CHART CARD
        JPanel chartCard = new JPanel(new BorderLayout(10, 15));
        chartCard.setBackground(card);
        chartCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel chartTitle = new JLabel("Student Performance Analysis");
        chartTitle.setForeground(white);
        chartTitle.setFont(new Font("Arial", Font.BOLD, 17));
        chartCard.add(chartTitle, BorderLayout.NORTH);

        comparisonChart = new ActualVsPredictedChart();
        residualChart = new ResidualChart();

        JTabbedPane chartTabs = new JTabbedPane();
        chartTabs.addTab("Actual vs Predicted", comparisonChart);
        chartTabs.addTab("Residual Analysis", residualChart);
        chartCard.add(chartTabs, BorderLayout.CENTER);

        // PREDICTION PANEL
        JPanel predict = new JPanel();
        predict.setBackground(card);
        predict.setLayout(new BoxLayout(predict, BoxLayout.Y_AXIS));
        predict.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        predict.setPreferredSize(new Dimension(300, 0));

        JLabel predictTitle = new JLabel("New Prediction");
        predictTitle.setFont(new Font("Arial", Font.BOLD, 20));
        predictTitle.setForeground(cyan);

        JLabel inputLabel = new JLabel("Enter Study Hours");
        inputLabel.setForeground(white);

        hoursInput = new JTextField("6");
        hoursInput.setMaximumSize(new Dimension(300, 40));
        hoursInput.setFont(new Font("Arial", Font.PLAIN, 17));

        result = new JLabel("Prediction will appear here");
        result.setForeground(new Color(74, 222, 128));
        result.setFont(new Font("Arial", Font.BOLD, 17));

        JLabel model = new JLabel("Model: Linear Regression");
        model.setForeground(Color.LIGHT_GRAY);

        JButton predictButton = new JButton("PREDICT SCORE");
        styleButton(predictButton, cyan);
        predictButton.addActionListener(e -> predictScore());

        JButton uploadButton = new JButton("Upload CSV Dataset");
        styleButton(uploadButton, new Color(0, 180, 200));
        uploadButton.addActionListener(e -> {
            CSVLoader.Dataset data = CSVLoader.load(this);

            if (data != null) {
                activeHours = data.hours;
                activeScores = data.scores;
                activeModel.train(activeHours, activeScores);
                updateMetrics();

                if (comparisonChart != null) comparisonChart.repaint();
                if (residualChart != null) residualChart.repaint();

                result.setText("Dataset loaded! Model retrained successfully.");
                JOptionPane.showMessageDialog(this, "ML Model Updated Successfully!");
            }
        });

        // LLVM BENCHMARK BUTTON - declared once and used below
        JButton benchmarkButton = new JButton("Run LLVM Benchmark");
        styleButton(benchmarkButton, cyan);
        benchmarkButton.addActionListener(e -> {
            benchmarkButton.setEnabled(false);
            benchmarkButton.setText("Benchmark Running...");

            Thread benchmarkThread = new Thread(() -> {
                try {
                    Benchmark.run();
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        this,
                        "Benchmark finished. Check the terminal for results."
                    ));
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        this,
                        "Benchmark failed: " + ex.getMessage(),
                        "Benchmark Error",
                        JOptionPane.ERROR_MESSAGE
                    ));
                } finally {
                    SwingUtilities.invokeLater(() -> {
                        benchmarkButton.setEnabled(true);
                        benchmarkButton.setText("Run LLVM Benchmark");
                    });
                }
            });

            benchmarkThread.setName("MLTRACE-LLVM-Benchmark");
            benchmarkThread.start();
        });

        // Add prediction panel components in order
        predict.add(predictTitle);
        predict.add(Box.createVerticalStrut(30));
        predict.add(inputLabel);
        predict.add(Box.createVerticalStrut(10));
        predict.add(hoursInput);
        predict.add(uploadButton);
        predict.add(Box.createVerticalStrut(20));
        predict.add(predictButton);
        predict.add(Box.createVerticalStrut(12));
        predict.add(benchmarkButton);
        predict.add(Box.createVerticalStrut(30));
        predict.add(result);
        predict.add(Box.createVerticalStrut(20));
        predict.add(model);

        // CENTER SECTION
        JPanel center = new JPanel(new BorderLayout(15, 0));
        center.setOpaque(false);
        center.add(chartCard, BorderLayout.CENTER);
        center.add(predict, BorderLayout.EAST);

        // FOOTER
        JLabel footer = new JLabel(
            "MLTRACE | Machine Learning Performance Analyzer | Java + LLVM"
        );
        footer.setForeground(Color.GRAY);
        footer.setHorizontalAlignment(SwingConstants.CENTER);

        // VERTICAL LAYOUT
        JPanel body = new JPanel(new BorderLayout(20, 20));
        body.setOpaque(false);
        body.add(header, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(20, 20));
        middle.setOpaque(false);
        middle.add(metricSection, BorderLayout.NORTH);
        middle.add(center, BorderLayout.CENTER);

        body.add(middle, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);

        main.add(body, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        setVisible(true);
    }

    // STANDARD METRIC CARD
    private JPanel createCard(String title, String value, String desc) {
        JPanel panel = new JPanel();
        panel.setBackground(card);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.LIGHT_GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(cyan);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 21));

        JLabel descriptionLabel = new JLabel(desc);
        descriptionLabel.setForeground(Color.GRAY);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(valueLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(descriptionLabel);

        return panel;
    }

    // LIVE METRIC CARD
    private JPanel createLiveCard(String title, JLabel value, String desc) {
        JPanel panel = new JPanel();
        panel.setBackground(card);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.LIGHT_GRAY);

        value.setForeground(cyan);
        value.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel descriptionLabel = new JLabel(desc);
        descriptionLabel.setForeground(Color.GRAY);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(value);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descriptionLabel);

        return panel;
    }

    // SIDEBAR NAVIGATION
    private void addNav(JPanel panel, String name, Runnable action) {
        JButton button = new JButton(name);
        button.setMaximumSize(new Dimension(190, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(white);
        button.setBackground(new Color(30, 41, 59));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.addActionListener(e -> action.run());

        panel.add(button);
        panel.add(Box.createVerticalStrut(12));
    }

    // BUTTON STYLE
    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setMaximumSize(new Dimension(300, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // UPDATE ML METRICS
    private void updateMetrics() {
        if (activeHours == null || activeScores == null ||
            activeHours.length == 0 || activeHours.length != activeScores.length) {
            maeValue.setText("N/A");
            rmseValue.setText("N/A");
            r2Value.setText("N/A");
            rowsValue.setText("0");
            return;
        }

        double[] predicted = new double[activeHours.length];

        for (int i = 0; i < activeHours.length; i++) {
            predicted[i] = activeModel.predict(activeHours[i]);
        }

        ModelMetrics.Result metrics =
            ModelMetrics.evaluate(activeScores, predicted);

        maeValue.setText(String.format("%.4f", metrics.mae));
        rmseValue.setText(String.format("%.4f", metrics.rmse));
        r2Value.setText(Double.isNaN(metrics.r2)
            ? "N/A" : String.format("%.4f", metrics.r2));
        rowsValue.setText(String.valueOf(activeHours.length));
    }

    // PREDICTION
    private void predictScore() {
        try {
            double hours = Double.parseDouble(hoursInput.getText().trim());

            if (!Double.isFinite(hours) || hours < 0) {
                result.setText("Enter valid study hours!");
                return;
            }

            double prediction = activeModel.predict(hours);
            prediction = Math.max(0, Math.min(100, prediction));

            result.setText(String.format(
                "Predicted Score: %.2f / 100", prediction
            ));

            PredictionHistory.addPrediction(hours, prediction);

        } catch (NumberFormatException ex) {
            result.setText("Enter a valid number!");
        }
    }

    // OPEN GENERATED REPORT
    private void openReport() {
        try {
            Desktop.getDesktop().open(
                new File("output/reports/MLTRACE_Report.txt")
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Report not found: " + ex.getMessage(),
                "Report",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // ACTUAL VS PREDICTED CHART
    private class ActualVsPredictedChart extends JPanel {
        ActualVsPredictedChart() {
            setBackground(card);
            setPreferredSize(new Dimension(450, 300));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();
            int left = 45, right = 20, top = 45, bottom = 45;
            int plotWidth = width - left - right;
            int plotHeight = height - top - bottom;

            g2.setColor(white);
            g2.drawString("Actual vs Predicted Scores", left, 18);

            g2.setColor(cyan);
            g2.drawLine(left, 30, left + 20, 30);
            g2.drawString("Actual", left + 25, 34);

            g2.setColor(new Color(251, 146, 60));
            g2.drawLine(left + 100, 30, left + 120, 30);
            g2.drawString("Predicted", left + 125, 34);

            for (int i = 0; i <= 5; i++) {
                int y = top + i * plotHeight / 5;
                g2.setColor(new Color(71, 85, 105));
                g2.drawLine(left, y, width - right, y);
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawString(String.valueOf(100 - i * 20), 8, y + 5);
            }

            int n = activeHours.length;
            if (n == 0 || plotWidth <= 0 || plotHeight <= 0) {
                g2.dispose();
                return;
            }

            Path2D actualPath = new Path2D.Double();
            Path2D predictedPath = new Path2D.Double();

            for (int i = 0; i < n; i++) {
                int x = left + (n == 1 ? plotWidth / 2 : i * plotWidth / (n - 1));

                double actual = Math.max(0, Math.min(100, activeScores[i]));
                double predicted = Math.max(0, Math.min(100,
                    activeModel.predict(activeHours[i])));

                int actualY = top + plotHeight - (int) (actual * plotHeight / 100.0);
                int predictedY = top + plotHeight - (int) (predicted * plotHeight / 100.0);

                if (i == 0) {
                    actualPath.moveTo(x, actualY);
                    predictedPath.moveTo(x, predictedY);
                } else {
                    actualPath.lineTo(x, actualY);
                    predictedPath.lineTo(x, predictedY);
                }

                g2.setColor(cyan);
                g2.fillOval(x - 5, actualY - 5, 10, 10);

                g2.setColor(new Color(251, 146, 60));
                g2.fillOval(x - 5, predictedY - 5, 10, 10);
            }

            g2.setStroke(new BasicStroke(3));
            g2.setColor(cyan);
            g2.draw(actualPath);
            g2.setColor(new Color(251, 146, 60));
            g2.draw(predictedPath);

            g2.dispose();
        }
    }

    // RESIDUAL ANALYSIS CHART
    private class ResidualChart extends JPanel {
        ResidualChart() {
            setBackground(card);
            setPreferredSize(new Dimension(450, 300));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();
            int left = 50, right = 20, top = 40, bottom = 40;
            int plotWidth = width - left - right;
            int plotHeight = height - top - bottom;
            int n = activeHours.length;

            if (n == 0 || plotWidth <= 0 || plotHeight <= 0) {
                g2.dispose();
                return;
            }

            double[] residuals = new double[n];
            double maxError = 1.0;

            for (int i = 0; i < n; i++) {
                residuals[i] = activeScores[i] - activeModel.predict(activeHours[i]);
                maxError = Math.max(maxError, Math.abs(residuals[i]));
            }

            maxError *= 1.2;
            int zeroY = top + plotHeight / 2;

            g2.setColor(white);
            g2.drawString("Residual Error Analysis", left, 20);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(
                2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                0, new float[]{6, 5}, 0
            ));
            g2.drawLine(left, zeroY, width - right, zeroY);

            g2.setColor(new Color(71, 85, 105));
            for (int i = 0; i <= 4; i++) {
                int y = top + i * plotHeight / 4;
                g2.drawLine(left, y, width - right, y);
            }

            for (int i = 0; i < n; i++) {
                int x = left + (n == 1 ? plotWidth / 2 : i * plotWidth / (n - 1));
                int y = zeroY - (int) (residuals[i] / maxError * plotHeight / 2.0);

                g2.setColor(residuals[i] >= 0
                    ? new Color(52, 211, 153)
                    : new Color(251, 146, 60));
                g2.fillOval(x - 6, y - 6, 12, 12);

                g2.setColor(white);
                g2.drawString(String.format("%.2f", residuals[i]), x - 15, y - 12);
            }

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawString("Zero Error", left + 5, zeroY - 7);
            g2.drawString("Data Points", width / 2 - 30, height - 8);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Dashboard::new);
    }
}
