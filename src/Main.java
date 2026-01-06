import java.io.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        String filePath = "data/sample_data.csv";
        String delimiter = ",";
        double filterThreshold = 50; // Example: filter values >= 50

        try {
            List<String[]> records = FileReaderUtil.readCSV(filePath, delimiter);
            Map<Integer, ColumnStatistics> statsMap = DataAnalyzer.analyze(records);

            // Dashboard output
            for (int i = 0; i < records.get(0).length; i++) {
                ColumnStatistics colStats = statsMap.get(i);
                System.out.println("\nColumn: " + colStats.getColumnName());
                System.out.println("-------------------");
                System.out.println("Total Records: " + colStats.getTotalRecords());
                System.out.println("Average: " + colStats.getAverage());
                System.out.println("Max: " + colStats.getMax());
                System.out.println("Min: " + colStats.getMin());
                System.out.println("Top 3 values: " + colStats.getTopN(3));
                System.out.println("Filtered values >= " + filterThreshold + ": " + colStats.getFilteredValues(filterThreshold));
            }

            // Export summary to CSV
            exportSummary(statsMap, "data/summary_output.csv");
            System.out.println("\nSummary exported to data/summary_output.csv");

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    public static void exportSummary(Map<Integer, ColumnStatistics> statsMap, String outFilePath) {
        try (PrintWriter pw = new PrintWriter(new File(outFilePath))) {
            pw.println("Column,Total,Average,Min,Max,Top3Values");
            for (ColumnStatistics col : statsMap.values()) {
                pw.printf("%s,%d,%.2f,%.2f,%.2f,%s\n",
                        col.getColumnName(),
                        col.getTotalRecords(),
                        col.getAverage(),
                        col.getMin(),
                        col.getMax(),
                        col.getTopN(3));
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error writing summary CSV: " + e.getMessage());
        }
    }
}
