import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import java.util.Map;

public class DashboardGUI {

    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField filterField;
    private JButton loadButton, filterButton, exportButton;
    private Map<Integer, ColumnStatistics> statsMap;
    private String[] columnNames;

    public DashboardGUI() {
        frame = new JFrame("Java File Processing & Data Analyzer (AI-Assisted)");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());

        // Top panel with buttons
        JPanel topPanel = new JPanel();
        loadButton = new JButton("Load CSV");
        filterField = new JTextField(5);
        filterButton = new JButton("Filter >= ");
        exportButton = new JButton("Export Summary");
        topPanel.add(loadButton);
        topPanel.add(new JLabel("Filter Threshold:"));
        topPanel.add(filterField);
        topPanel.add(filterButton);
        topPanel.add(exportButton);

        panel.add(topPanel, BorderLayout.NORTH);

        // Table for stats
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        frame.add(panel);
        frame.setVisible(true);

        addListeners();
    }

    private void addListeners() {
        // Load CSV
        loadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(frame);
            if(result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    List<String[]> records = FileReaderUtil.readCSV(file.getAbsolutePath(), ",");
                    statsMap = DataAnalyzer.analyze(records);
                    columnNames = records.get(0); // headers
                    updateTable(statsMap, 0.0); // initially no filter
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error loading file: " + ex.getMessage());
                }
            }
        });

        // Filter button
        filterButton.addActionListener(e -> {
            if(statsMap == null) return;
            try {
                double threshold = Double.parseDouble(filterField.getText());
                updateTable(statsMap, threshold);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Enter a valid number for filter");
            }
        });

        // Export button
        exportButton.addActionListener(e -> {
            if(statsMap == null) return;
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(frame);
            if(result == JFileChooser.APPROVE_OPTION) {
                File outFile = fileChooser.getSelectedFile();
                Main.exportSummary(statsMap, outFile.getAbsolutePath());
                JOptionPane.showMessageDialog(frame, "Summary exported to " + outFile.getAbsolutePath());
            }
        });
    }

    private void updateTable(Map<Integer, ColumnStatistics> statsMap, double threshold) {
        // Clear previous table
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        String[] headers = {"Column", "Total", "Average", "Min", "Max", "Top3 Values", "Filtered Values >= " + threshold};
        tableModel.setColumnIdentifiers(headers);

        for(int i=0; i<columnNames.length; i++){
            ColumnStatistics col = statsMap.get(i);
            tableModel.addRow(new Object[]{
                    col.getColumnName(),
                    col.getTotalRecords(),
                    String.format("%.2f", col.getAverage()),
                    String.format("%.2f", col.getMin()),
                    String.format("%.2f", col.getMax()),
                    col.getTopN(3),
                    col.getFilteredValues(threshold)
            });
        }
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(DashboardGUI::new);
    }
}
