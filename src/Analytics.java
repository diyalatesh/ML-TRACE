
public class Analytics {

    public static void analyze(double[] x, double[] y) {

        double sumX = 0, sumY = 0;
        double min = y[0], max = y[0];

        for (int i = 0; i < y.length; i++) {
            sumX += x[i];
            sumY += y[i];

            if (y[i] < min) min = y[i];
            if (y[i] > max) max = y[i];
        }

        double meanX = sumX / x.length;
        double meanY = sumY / y.length;

        double variance = 0;
        double covariance = 0;
        double varianceX = 0;

        for (int i = 0; i < y.length; i++) {
            variance += Math.pow(y[i] - meanY, 2);
            varianceX += Math.pow(x[i] - meanX, 2);
            covariance += (x[i] - meanX) * (y[i] - meanY);
        }

        double sd = Math.sqrt(variance / y.length);
        double correlation = covariance /
            Math.sqrt(varianceX * variance);

        System.out.println("\n===== DATA SCIENCE ANALYSIS =====");
        System.out.printf("Average Study Hours: %.2f%n", meanX);
        System.out.printf("Average Score: %.2f%n", meanY);
        System.out.printf("Highest Score: %.2f%n", max);
        System.out.printf("Lowest Score: %.2f%n", min);
        System.out.printf("Standard Deviation: %.2f%n", sd);
        System.out.printf("Correlation: %.4f%n", correlation);
    }
}
