
public class ModelMetrics {

    public static class Result {
        public double mae, mse, rmse, r2;

        Result(double mae, double mse, double rmse, double r2) {
            this.mae = mae;
            this.mse = mse;
            this.rmse = rmse;
            this.r2 = r2;
        }
    }

    public static Result evaluate(double[] actual, double[] predicted) {

        if (actual == null || predicted == null ||
            actual.length == 0 || actual.length != predicted.length) {
            throw new IllegalArgumentException("Invalid datasets");
        }

        int n = actual.length;
        double mae = 0, mse = 0, mean = 0;

        for (double v : actual) mean += v;
        mean /= n;

        double sst = 0, sse = 0;

        for (int i = 0; i < n; i++) {
            double error = actual[i] - predicted[i];

            mae += Math.abs(error);
            mse += error * error;
            sse += error * error;
            sst += Math.pow(actual[i] - mean, 2);
        }

        mae /= n;
        mse /= n;

        double rmse = Math.sqrt(mse);
        double r2 = sst == 0 ? Double.NaN : 1 - sse / sst;

        System.out.println("\n===== ADVANCED MODEL METRICS =====");
        System.out.printf("MAE  : %.4f%n", mae);
        System.out.printf("MSE  : %.4f%n", mse);
        System.out.printf("RMSE : %.4f%n", rmse);
        System.out.printf("R2   : %.4f%n", r2);

        return new Result(mae, mse, rmse, r2);
    }
}
