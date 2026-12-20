import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MergeSort {
    public static void mergeSort(int[] salaries, String[] rows, int[] tempSalaries, String[] tempRows, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(salaries, rows, tempSalaries, tempRows, left, mid);
        mergeSort(salaries, rows, tempSalaries, tempRows, mid + 1, right);
        merge(salaries, rows, tempSalaries, tempRows, left, mid, right);
    }

    private static void merge(int[] salaries, String[] rows, int[] tempSalaries, String[] tempRows, int left, int mid, int right) {
        for (int i = left; i <= right; i++) {
            tempSalaries[i] = salaries[i];
            tempRows[i] = rows[i];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (tempSalaries[i] <= tempSalaries[j]) {
                salaries[k] = tempSalaries[i];
                rows[k] = tempRows[i];
                i++;
            } else {
                salaries[k] = tempSalaries[j];
                rows[k] = tempRows[j];
                j++;
            }
            k++;
        }

        while (i <= mid) {
            salaries[k] = tempSalaries[i];
            rows[k] = tempRows[i];
            i++;
            k++;
        }
    }

    private static int findColumnIndex(String header, String columnName) {
        String[] cols = header.split(",");
        for (int i = 0; i < cols.length; i++) {
            if (cols[i].trim().equalsIgnoreCase(columnName)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Column not found: " + columnName);
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "../dataset/salaries.csv";
        String outputPath = args.length > 1 ? args[1] : "sorted_salaries_merge.csv";

        long programStart = System.nanoTime();
        String header;
        List<Integer> salaryList = new ArrayList<>(160000);
        List<String> rowList = new ArrayList<>(160000);

        long readStart = System.nanoTime();
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath), 65536)) {
            header = br.readLine();
            if (header == null) {
                throw new IOException("Empty CSV file: " + inputPath);
            }
            int colIdx = findColumnIndex(header, "salary_in_usd");

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                int salaryUsd = Integer.parseInt(parts[colIdx].trim());
                salaryList.add(salaryUsd);
                rowList.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading dataset: " + e.getMessage());
            return;
        }
        long readEnd = System.nanoTime();

        int n = salaryList.size();
        int[] salaries = new int[n];
        String[] rows = new String[n];
        for (int i = 0; i < n; i++) {
            salaries[i] = salaryList.get(i);
            rows[i] = rowList.get(i);
        }

        int[] tempSalaries = new int[n];
        String[] tempRows = new String[n];

        long sortStart = System.nanoTime();
        mergeSort(salaries, rows, tempSalaries, tempRows, 0, n - 1);
        long sortEnd = System.nanoTime();

        long writeStart = System.nanoTime();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath), 65536)) {
            bw.write(header);
            bw.newLine();
            for (int i = 0; i < n; i++) {
                bw.write(rows[i]);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing output: " + e.getMessage());
            return;
        }
        long writeEnd = System.nanoTime();
        long programEnd = System.nanoTime();

        double readMs = (readEnd - readStart) / 1_000_000.0;
        double sortMs = (sortEnd - sortStart) / 1_000_000.0;
        double writeMs = (writeEnd - writeStart) / 1_000_000.0;
        double totalMs = (programEnd - programStart) / 1_000_000.0;

        System.out.println("=== Merge Sort Results ===");
        System.out.println("Input File     : " + inputPath);
        System.out.println("Output File    : " + outputPath);
        System.out.println("Sort Column    : salary_in_usd");
        System.out.println("Records Sorted : " + n);
        System.out.println("Min Salary USD : " + salaries[0]);
        System.out.println("Max Salary USD : " + salaries[n - 1]);
        System.out.printf("Read Time      : %.3f ms%n", readMs);
        System.out.printf("Sort Time      : %.3f ms (%.3f s)%n", sortMs, sortMs / 1000.0);
        System.out.printf("Write Time     : %.3f ms%n", writeMs);
        System.out.printf("Total Time     : %.3f ms (%.3f s)%n", totalMs, totalMs / 1000.0);
    }
}
