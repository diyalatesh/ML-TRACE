
import data.Dataset;
import ml.LinearRegression;

public class Main {

    public static void main(String[] args) {

        double[] hours = {1, 2, 3, 4, 5};
        double[] scores = {35, 42, 50, 58, 65};

        Dataset dataset = new Dataset(
            "Student Performance", hours, scores
        );

        LinearRegression model = new LinearRegression();

        model.train(hours, scores);
        double[] predicted = new double[scores.length];

for (int i = 0; i < hours.length; i++) {
    predicted[i] = model.predict(hours[i]);
}

ModelMetrics.evaluate(scores, predicted);


        System.out.println("===== MLTRACE =====");

        dataset.display();
        Analytics.analyze(hours, scores);


        System.out.println("\n===== MODEL RESULTS =====");

        System.out.println("Slope: " + model.getSlope());

        System.out.println("Intercept: " + model.getIntercept());

        System.out.println("MAE: " +
            model.evaluate(hours, scores));

        System.out.println("\n===== PREDICTION =====");

        System.out.println(
            "Predicted score for 6 hours: "
            + model.predict(6)
        );
        LLVMBridge.executePrediction(model.predict(6));
        Benchmark.run();
    }
}
