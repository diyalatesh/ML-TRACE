
package ml;

public class LinearRegression implements MLModel {

    private double slope;
    private double intercept;

    @Override
    public void train(double[] x, double[] y) {

        int n = x.length;

        if (n != y.length || n < 2) {
            throw new IllegalArgumentException("Invalid training data");
        }

        double sumX = 0, sumY = 0;
        double sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            sumX += x[i];
            sumY += y[i];
            sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i];
        }

        double denominator = n * sumX2 - sumX * sumX;

        if (denominator == 0) {
            throw new IllegalArgumentException("Cannot fit regression");
        }

        slope = (n * sumXY - sumX * sumY) / denominator;

        intercept = (sumY - slope * sumX) / n;
    }

    @Override
    public double predict(double x) {
        return slope * x + intercept;
    }

    @Override
    public double evaluate(double[] x, double[] y) {

        double error = 0;

        for (int i = 0; i < x.length; i++) {
            error += Math.abs(y[i] - predict(x[i]));
        }

        return error / x.length;
    }

    public double getSlope() {
        return slope;
    }

    public double getIntercept() {
        return intercept;
    }
}
