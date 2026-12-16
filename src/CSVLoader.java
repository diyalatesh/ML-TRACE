
import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;

public class CSVLoader {

    public static class Dataset {
        public double[] hours;
        public double[] scores;

        Dataset(double[] h, double[] s) {
            hours = h;
            scores = s;
        }
    }

    public static Dataset load(Component parent) {
        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(parent) !=
                JFileChooser.APPROVE_OPTION)
            return null;

        java.util.List<Double> h = new ArrayList<>();
java.util.List<Double> s = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(chooser.getSelectedFile()))) {

            String line;
            int row = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] values = line.split(",");

                if (values.length < 2)
                    throw new Exception("Invalid CSV columns");

                try {
                    h.add(Double.parseDouble(values[0].trim()));
                    s.add(Double.parseDouble(values[1].trim()));
                } catch (NumberFormatException e) {
                    if (row > 0)
                        throw new Exception("Invalid data at row " + (row + 1));
                }

                row++;
            }

            if (h.isEmpty())
                throw new Exception("No valid dataset found");

            double[] hours = h.stream().mapToDouble(Double::doubleValue).toArray();
            double[] scores = s.stream().mapToDouble(Double::doubleValue).toArray();

            JOptionPane.showMessageDialog(parent,
                    "Dataset loaded successfully!\nRows: " + hours.length);

            return new Dataset(hours, scores);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "CSV Error: " + e.getMessage());
            return null;
        }
    }
}
