
package data;

public class Dataset {

    private String datasetName;
    private double[] features;
    private double[] targets;

    // Constructor
    public Dataset(String name, double[] x, double[] y) {
        if (x.length != y.length || x.length == 0) {
            throw new IllegalArgumentException(
                "Invalid dataset dimensions");
        }

        datasetName = name;
        features = x.clone();
        targets = y.clone();
    }

    public String getDatasetName() {
        return datasetName;
    }

    public int getRowCount() {
        return features.length;
    }

    public double getFeature(int index) {
        return features[index];
    }

    public double getTarget(int index) {
        return targets[index];
    }

    public void display() {
        System.out.println("Dataset: " + datasetName);
        System.out.println("Total Rows: " + getRowCount());

        for (int i = 0; i < features.length; i++) {
            System.out.println(
                features[i] + " -> " + targets[i]);
        }
    }
}
