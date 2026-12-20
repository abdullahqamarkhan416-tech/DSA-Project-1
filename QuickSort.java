import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class QuickSort {
    public static void quickSort(int[] salaries, String[] rows, int low, int high) {
        while (low < high) {
            int p = hoarePartition(salaries, rows, low, high);
            if (p - low < high - p) {
                quickSort(salaries, rows, low, p);
                low = p + 1;
            } else {
                quickSort(salaries, rows, p + 1, high);
                high = p;
            }
        }
    }

    private static int hoarePartition(int[] salaries, String[] rows, int low, int high) {
        int mid = low + (high - low) / 2;
        int pivot = medianOfThree(salaries[low], salaries[mid], salaries[high]);
        int i = low - 1;
        int j = high + 1;

        while (true) {
            do {
                i++;
            } while (salaries[i] < pivot);

            do {
                j--;
            } while (salaries[j] > pivot);

            if (i >= j) {
                return j;
            }

            int tempSalary = salaries[i];
            salaries[i] = salaries[j];
            salaries[j] = tempSalary;

            String tempRow = rows[i];
            rows[i] = rows[j];
            rows[j] = tempRow;
        }
    }

    private static int medianOfThree(int a, int b, int c) {
        if ((a <= b && b <= c) || (c <= b && b <= a)) return b;
        if ((b <= a && a <= c) || (c <= a && a <= b)) return a;
        return c;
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
        String outputPath = args.length > 1 ? args[1] : "sorted_salaries_quick.csv";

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

        long sortStart = System.nanoTime();
        quickSort(salaries, rows, 0, n - 1);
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

        System.out.println("=== Quick Sort Results ===");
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
