
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PredictionHistory extends JFrame {

    static DefaultTableModel model =
        new DefaultTableModel(
            new String[]{"Study Hours", "Predicted Score"},
            0
        );

    public PredictionHistory() {
        setTitle("MLTRACE - Prediction History");
        setSize(550, 350);
        setLocationRelativeTo(null);

        JTable table = new JTable(model);
        table.setRowHeight(30);

        add(new JLabel("PREDICTION HISTORY",
            SwingConstants.CENTER), BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        setVisible(true);
    }

    public static void addPrediction(double hours, double score) {
        model.addRow(new Object[]{hours, score});
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PredictionHistory::new);
    }
}
