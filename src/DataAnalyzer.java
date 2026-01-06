import java.util.*;

public class DataAnalyzer {

    public static Map<Integer, ColumnStatistics> analyze(List<String[]> records) {
        Map<Integer, ColumnStatistics> statsMap = new HashMap<>();
        if (records.isEmpty()) return statsMap;

        String[] headers = records.get(0);
        int columns = headers.length;

        for (int i = 0; i < columns; i++) {
            statsMap.put(i, new ColumnStatistics(headers[i]));
        }

        for (int r = 1; r < records.size(); r++) {
            String[] row = records.get(r);
            for (int c = 0; c < columns; c++) {
                try {
                    double val = Double.parseDouble(row[c]);
                    statsMap.get(c).addValue(val);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("Invalid or missing value at row " + (r+1) + ", column " + headers[c] + ": " + (c < row.length ? row[c] : "MISSING"));
                }
            }
        }

        return statsMap;
    }
}
