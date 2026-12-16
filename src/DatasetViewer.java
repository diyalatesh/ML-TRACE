
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DatasetViewer extends JFrame {

    DatasetViewer() {
        setTitle("MLTRACE - Dataset Viewer");
        setSize(600, 400);
        setLocationRelativeTo(null);

        String[] columns = {"Study Hours", "Scores"};

        Object[][] data = {
            {1, 35},
            {2, 42},
            {3, 50},
            {4, 58},
            {5, 65}
        };

        DefaultTableModel model =
            new DefaultTableModel(data, columns);

        JTable table = new JTable(model);
        table.setRowHeight(35);

        JLabel title = new JLabel(
            "STUDENT PERFORMANCE DATASET",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 20));

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DatasetViewer::new);
    }
}
