package org.example;

import java.util.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.statistics.HistogramDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class ShootingSimulation {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.printf("Введите alpha: ");
        int alpha = sc.nextInt();
        System.out.printf("Введите L: ");
        int L = sc.nextInt();
        System.out.printf("Введите mv: ");
        int mv = sc.nextInt();
        System.out.printf("Введите sigmaV: ");
        int sigmaV = sc.nextInt();
        System.out.printf("Введите mAlpha: ");
        int mAlpha = sc.nextInt();
        System.out.printf("Введите sigmaAlpha: ");
        int sigmaAlpha = sc.nextInt();
        System.out.printf("Введите numTrials: ");
        int numTrials = sc.nextInt();
        System.out.printf("Введите delta: ");
        int delta = sc.nextInt();
        /*
        пример входных данных
        int alpha = 45;
        int L = 1000;
        int mv = 100;
        int sigmaV = 10;
        int mAlpha = 45;
        int sigmaAlpha = 5;
        int numTrials = 5000;
        int delta = 30;
        */
        List<Double> distances = runSimulation(alpha, L, mv, sigmaV, mAlpha, sigmaAlpha, numTrials, delta);
        List<Double> means = new ArrayList<>();
        List<Double> variances = new ArrayList<>();

        double meanDistance = 0;
        double variance = 0;

        for (int i = 2; i <= numTrials; i++) {
            List<Double> subset = distances.subList(0, i);
            meanDistance = calculateMean(subset);
            variance = calculateVariance(subset, meanDistance);
            means.add(meanDistance);
            variances.add(variance);
        }

        plotSimulationDistances(numTrials, means, variances, distances, meanDistance, variance);
    }

    private static List<Double> runSimulation(int alpha, int L, int mv, int sigmaV, int mAlpha, int sigmaAlpha,
                                              int numTrials, int delta) {
        List<Double> distances = new ArrayList<>();
        int counter = 0;

        Random random = new Random();

        for (int numTrial = 0; numTrial < numTrials; numTrial++) {
            double v = random.nextGaussian() * sigmaV + mv;
            double alphaDeg = random.nextGaussian() * sigmaAlpha + mAlpha;
            double alphaRad = Math.toRadians(alphaDeg);

            double range = (Math.pow(v, 2) * Math.sin(2 * alphaRad)) / 9.8;

            if (range >= L - delta / 2 && range <= L + delta / 2) {
                counter++;
            }

            distances.add(range);
        }

        double probability = (double) counter / numTrials;
        System.out.println("Всего в мишень размером " + delta + " попало " + counter + " снарядов" +
                " вероятность попадания = " + probability);

        return distances;
    }

    private static void plotSimulationDistances(int numTrials, List<Double> means, List<Double> variances,
                                                List<Double> distances, double meanDistance, double variance) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Моделирование стрельбы");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JFreeChart meanChart = createLineChart(numTrials, means, "Количество испытаний", "Среднее расстояние", "График среднего расстояния");
            JFreeChart varianceChart = createLineChart(numTrials, variances, "Количество испытаний", "Дисперсия", "График дисперсии");
            JFreeChart histogramChart = createHistogramChart(distances, "Гистограмма расстояний", "Расстояние", "Частота");

            // Отображение трех графиков в одном окне
            JPanel panel = new JPanel(new GridLayout(3, 1));
            panel.add(new ChartPanel(meanChart));
            panel.add(new ChartPanel(varianceChart));
            panel.add(new ChartPanel(histogramChart));

            frame.setContentPane(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static JFreeChart createLineChart(int numTrials, List<Double> values, String xAxisLabel, String yAxisLabel, String title) {
        JFreeChart chart = ChartFactory.createXYLineChart(
                title, xAxisLabel, yAxisLabel, createDataset(values, "Значения"));

        XYPlot plot = (XYPlot) chart.getPlot();

        NumberAxis xAxis = (NumberAxis) plot.getDomainAxis();
        xAxis.setRange(0, numTrials);

        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setRange(0, calculateMaxValue(values));

        plot.setRenderer(new XYLineAndShapeRenderer());

        return chart;
    }

    private static JFreeChart createHistogramChart(List<Double> values, String title, String xAxisLabel, String yAxisLabel) {
        JFreeChart chart = ChartFactory.createHistogram(
                title, xAxisLabel, yAxisLabel, createHistogramDataset(values, "Частота"));

        XYPlot plot = (XYPlot) chart.getPlot();
        NumberAxis xAxis = (NumberAxis) plot.getDomainAxis();
        xAxis.setTickUnit(new NumberTickUnit(50));

        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setAutoRangeIncludesZero(true);

        return chart;
    }



    private static double calculateMaximumYValue(List<Double> means, List<Double> variances, List<Double> distances) {
        double maxMean = calculateMaxValue(means);
        double maxVariance = calculateMaxValue(variances);
        double maxDistance = calculateMaxValue(distances);

        return Math.max(maxMean, Math.max(maxVariance, maxDistance));
    }

    private static double calculateMaxValue(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
    }

    private static void plotSeries(XYPlot plot, List<Double> values, String label) {
        plot.setDataset(plot.getDatasetCount(), createDataset(values, label));
    }

    private static void plotHistogram(XYPlot plot, List<Double> values, String label) {
        plot.setDataset(plot.getDatasetCount(), createHistogramDataset(values, label));
    }

    private static XYDataset createDataset(List<Double> values, String label) {
        XYSeries series = new XYSeries(label);
        for (int i = 1; i < values.size(); i++) {
            series.add(i, values.get(i));
        }
        return new XYSeriesCollection(series);
    }

    private static IntervalXYDataset createHistogramDataset(List<Double> values, String label) {
        HistogramDataset dataset = new HistogramDataset();
        double[] valueArray = values.stream().mapToDouble(Double::doubleValue).toArray();
        dataset.addSeries(label, valueArray, 50);
        return dataset;
    }

    private static XYTextAnnotation createTextAnnotation(double meanDistance, double variance) {
        return new XYTextAnnotation(
                "Mean Distance: " + String.format("%.2f", meanDistance) +
                        "\nVariance: " + String.format("%.2f", variance),
                0.95, 0.95);
    }

    private static double calculateMean(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private static double calculateVariance(List<Double> values, double mean) {
        return values.stream().mapToDouble(x -> Math.pow(x - mean, 2)).sum() / (values.size() - 1);
    }
}
