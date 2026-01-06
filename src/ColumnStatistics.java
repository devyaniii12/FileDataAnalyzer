import java.util.*;

public class ColumnStatistics {
    private String columnName;
    private int totalRecords = 0;
    private double sum = 0;
    private double min = Double.MAX_VALUE;
    private double max = Double.MIN_VALUE;
    private List<Double> allValues = new ArrayList<>();

    public ColumnStatistics(String columnName) {
        this.columnName = columnName;
    }

    public void addValue(double value) {
        totalRecords++;
        sum += value;
        min = Math.min(min, value);
        max = Math.max(max, value);
        allValues.add(value);
    }

    public int getTotalRecords() { return totalRecords; }
    public double getAverage() { return totalRecords == 0 ? 0 : sum / totalRecords; }
    public double getMin() { return min; }
    public double getMax() { return max; }

    public List<Double> getTopN(int n) {
        allValues.sort(Collections.reverseOrder());
        return allValues.subList(0, Math.min(n, allValues.size()));
    }

    public List<Double> getFilteredValues(double minValue) {
        List<Double> filtered = new ArrayList<>();
        for (double v : allValues) {
            if (v >= minValue) filtered.add(v);
        }
        return filtered;
    }

    public String getColumnName() { return columnName; }
}
