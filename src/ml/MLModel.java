
package ml;

public interface MLModel {

    void train(double[] x, double[] y);

    double predict(double x);

    double evaluate(double[] x, double[] y);
}
