import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class BSTSearch {
    static class BSTNode {
        int salaryUsd;
        int count;
        String sampleRow;
        BSTNode left;
        BSTNode right;

        BSTNode(int salaryUsd, String sampleRow) {
            this.salaryUsd = salaryUsd;
            this.count = 1;
            this.sampleRow = sampleRow;
        }
    }

    static class SalaryBST {
        private BSTNode root;
        private int uniqueNodes = 0;
        private int totalRecords = 0;

        public void insert(int salaryUsd, String row) {
            totalRecords++;
            if (root == null) {
                root = new BSTNode(salaryUsd, row);
                uniqueNodes++;
                return;
            }
            BSTNode curr = root;
            while (true) {
                if (salaryUsd == curr.salaryUsd) {
                    curr.count++;
                    return;
                } else if (salaryUsd < curr.salaryUsd) {
                    if (curr.left == null) {
                        curr.left = new BSTNode(salaryUsd, row);
                        uniqueNodes++;
                        return;
                    }
                    curr = curr.left;
                } else {
                    if (curr.right == null) {
                        curr.right = new BSTNode(salaryUsd, row);
                        uniqueNodes++;
                        return;
                    }
                    curr = curr.right;
                }
            }
        }

        public BSTNode search(int target) {
            BSTNode curr = root;
            while (curr != null) {
                if (target == curr.salaryUsd) {
                    return curr;
                } else if (target < curr.salaryUsd) {
                    curr = curr.left;
                } else {
                    curr = curr.right;
                }
            }
            return null;
        }

        public int getUniqueNodes() {
            return uniqueNodes;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public int getHeight() {
            if (root == null) return 0;
            ArrayDeque<BSTNode> queue = new ArrayDeque<>();
            queue.add(root);
            int height = 0;
            while (!queue.isEmpty()) {
                int levelSize = queue.size();
                height++;
                for (int i = 0; i < levelSize; i++) {
                    BSTNode node = queue.poll();
                    if (node.left != null) queue.add(node.left);
                    if (node.right != null) queue.add(node.right);
                }
            }
            return height;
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
        int[] targets = args.length > 1
                ? new int[]{Integer.parseInt(args[1])}
                : new int[]{15000, 145400, 230000, 800000, 999999};

        long totalStart = System.nanoTime();

        List<Integer> salaryList = new ArrayList<>(160000);
        List<String> rowList = new ArrayList<>(160000);

        long readStart = System.nanoTime();
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath), 65536)) {
            String header = br.readLine();
            if (header == null) {
                throw new IOException("Empty CSV file: " + inputPath);
            }
            int colIdx = findColumnIndex(header, "salary_in_usd");
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                salaryList.add(Integer.parseInt(parts[colIdx].trim()));
                rowList.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading dataset: " + e.getMessage());
            return;
        }
        long readEnd = System.nanoTime();

        SalaryBST bst = new SalaryBST();
        long buildStart = System.nanoTime();
        int n = salaryList.size();
        for (int i = 0; i < n; i++) {
            bst.insert(salaryList.get(i), rowList.get(i));
        }
        long buildEnd = System.nanoTime();

        int m = targets.length;
        BSTNode[] foundNodes = new BSTNode[m];
        double[] queryUs = new double[m];

        long searchAllStart = System.nanoTime();
        for (int i = 0; i < m; i++) {
            long qStart = System.nanoTime();
            foundNodes[i] = bst.search(targets[i]);
            long qEnd = System.nanoTime();
            queryUs[i] = (qEnd - qStart) / 1_000.0;
        }
        long searchAllEnd = System.nanoTime();
        long totalEnd = System.nanoTime();

        double readMs = (readEnd - readStart) / 1_000_000.0;
        double buildMs = (buildEnd - buildStart) / 1_000_000.0;
        double searchMs = (searchAllEnd - searchAllStart) / 1_000_000.0;
        double totalMs = (totalEnd - totalStart) / 1_000_000.0;

        System.out.println("=== Binary Search Tree (BST) Search Results ===");
        System.out.println("Input File       : " + inputPath);
        System.out.println("Search Column    : salary_in_usd");
        System.out.println("Records Inserted : " + bst.getTotalRecords());
        System.out.println("Unique BST Nodes : " + bst.getUniqueNodes());
        System.out.println("BST Height       : " + bst.getHeight());
        System.out.println();

        for (int i = 0; i < m; i++) {
            BSTNode node = foundNodes[i];
            if (node != null) {
                System.out.printf("Target: %-8d | FOUND     | Matches: %-5d | Time: %.3f us | Sample: %s%n",
                        targets[i], node.count, queryUs[i], node.sampleRow);
            } else {
                System.out.printf("Target: %-8d | NOT FOUND | Matches: 0     | Time: %.3f us%n",
                        targets[i], queryUs[i]);
            }
        }

        System.out.println();
        System.out.printf("File Read Time                 : %.3f ms%n", readMs);
        System.out.printf("BST Build Time                 : %.3f ms%n", buildMs);
        System.out.printf("BST Search Time (all %d)       : %.4f ms (%.2f us)%n",
                m, searchMs, (searchAllEnd - searchAllStart) / 1_000.0);
        System.out.printf("Total Time (read+build+search) : %.3f ms (%.3f s)%n", totalMs, totalMs / 1000.0);
    }
}
