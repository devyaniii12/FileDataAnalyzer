import java.io.*;
import java.util.*;

public class FileReaderUtil {

    public static List<String[]> readCSV(String filePath, String delimiter) throws IOException {
        List<String[]> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(delimiter);
                records.add(values);
            }
        }

        return records;
    }
}
