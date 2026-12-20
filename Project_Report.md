# Data Structures Project Report: Sorting and Searching on a Large Dataset

## 1. Dataset Overview

| Property | Details |
| :--- | :--- |
| **Dataset Name** | Global Data Science & AI Job Salaries (`salaries.csv`) |
| **Source** | Kaggle — Data Science Job Salaries Dataset |
| **Total Data Records (Rows)** | **151,445** (151,446 lines including header; exceeds the 100,000+ requirement) |
| **Number of Columns** | **11** |
| **Column Names** | `work_year`, `experience_level`, `employment_type`, `job_title`, `salary`, `salary_currency`, `salary_in_usd`, `employee_residence`, `remote_ratio`, `company_location`, `company_size` |
| **Target Numeric Column** | `salary_in_usd` (32-bit integer) |
| **Salary Range (USD)** | Min: **$15,000** · Max: **$800,000** · Mean: **$157,527** · Unique Values: **13,580** |
| **Runtime Environment** | OpenJDK 17 (`openjdk version "17.0.21.1"`), Linux x86_64 |

---

## 2. Sorting Algorithms Comparison (`salary_in_usd` Ascending)

Each sorting algorithm was implemented as a standalone Java program, compiled with `javac`, and executed on the full **151,445-record** CSV dataset. Both pure algorithm execution time (sorting in memory) and total program time (CSV read + sort + CSV write) were measured using `System.nanoTime()`.

| # | Algorithm | Time Complexity (Avg / Worst) | Space Complexity | Read Time (ms) | Pure Sort Time (ms) | Pure Sort Time (s) | Write Time (ms) | Total Program Time (ms) | Total Time (s) |
| :-: | :--- | :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | **Quick Sort** (Hoare + Median-of-3) | $O(n \log n)$ / $O(n^2)$ | $O(\log n)$ | 443.003 | **57.860** | **0.058 s** | 95.224 | **606.169** | **0.606 s** |
| 2 | **Heap Sort** | $O(n \log n)$ / $O(n \log n)$ | $O(1)$ | 480.386 | **68.945** | **0.069 s** | 81.066 | **640.981** | **0.641 s** |
| 3 | **Merge Sort** | $O(n \log n)$ / $O(n \log n)$ | $O(n)$ | 452.670 | **121.335** | **0.121 s** | 94.195 | **680.594** | **0.681 s** |
| 4 | **Selection Sort** | $O(n^2)$ / $O(n^2)$ | $O(1)$ | 443.139 | **15,477.944** | **15.478 s** | 75.045 | **16,006.974** | **16.007 s** |
| 5 | **Insertion Sort** | $O(n^2)$ / $O(n^2)$ | $O(1)$ | 422.355 | **25,326.177** | **25.326 s** | 72.810 | **25,831.688** | **25.832 s** |
| 6 | **Bubble Sort** | $O(n^2)$ / $O(n^2)$ | $O(1)$ | 474.029 | **73,082.561** | **73.083 s** | 75.309 | **73,654.047** | **73.654 s** |

### Key Speedup Summary
- **Fastest Sorting Algorithm:** **Quick Sort** (`57.860 ms` pure sort; `0.606 s` total)
- **Slowest Sorting Algorithm:** **Bubble Sort** (`73,082.561 ms` pure sort; `73.654 s` total)
- **Performance Ratio:** Quick Sort executed **1,263× faster** than Bubble Sort during the sorting phase (`57.86 ms` vs `73,082.56 ms`).

---

## 3. Searching Algorithms Results & Timings

### A. Binary Search (on Sorted File `sorted_salaries_merge.csv`)
Binary Search requires pre-sorted data. As specified in the project brief, the total time recorded includes reading the sorted CSV file into memory plus running the binary search queries (including lower-bound and upper-bound lookups to report exact match ranges).

| Target (`salary_in_usd`) | Status | Index Found | Sorted Index Range | Total Matches | Query Time ($\mu$s) | Sample Record |
| ---: | :--- | ---: | :--- | ---: | ---: | :--- |
| `15000` | FOUND | 3 | `[0 .. 3]` | 4 | 30.565 $\mu$s | `2022,MI,FT,Business Intelligence Developer,15000,USD,15000,GH,100,GH,M` |
| `145400` | FOUND | 75,111 | `[75100 .. 75129]` | 30 | 3.518 $\mu$s | `2025,SE,FT,Data Scientist,145400,USD,145400,US,0,US,M` |
| `230000` | FOUND | 128,964 | `[128862 .. 129561]` | 700 | 2.709 $\mu$s | `2025,SE,FT,Manager,230000,USD,230000,US,0,US,M` |
| `800000` | FOUND | 151,442 | `[151442 .. 151444]` | 3 | 2.339 $\mu$s | `2025,SE,FT,Architect,800000,USD,800000,US,0,US,M` |
| `999999` | NOT FOUND | — | — | 0 | 0.849 $\mu$s | — |

- **Sorted File Read Time:** `497.359 ms`
- **Binary Search Time (all 5 queries):** `0.0403 ms` (`40.29 µs`)
- **Total Time (including reading sorted file):** **`510.178 ms` (`0.510 s`)**

### B. Binary Search Tree (BST) Search (Built Directly from Unsorted `salaries.csv`)
The BST was implemented separately using `salary_in_usd` as the node key. Each node stores the salary value, a duplicate counter (`count`), and a sample record.

- **Records Inserted:** `151,445`
- **Unique BST Nodes Created:** `13,580`
- **Resulting BST Height:** `31`

| Target (`salary_in_usd`) | Status | Total Matches | Query Time ($\mu$s) | Sample Record |
| ---: | :--- | ---: | ---: | :--- |
| `15000` | FOUND | 4 | 12.125 $\mu$s | `2022,MI,FT,Business Intelligence Developer,15000,USD,15000,GH,100,GH,M` |
| `145400` | FOUND | 30 | 0.461 $\mu$s | `2025,SE,FT,Data Scientist,145400,USD,145400,US,0,US,M` |
| `230000` | FOUND | 700 | 0.520 $\mu$s | `2025,SE,FT,Manager,230000,USD,230000,US,0,US,M` |
| `800000` | FOUND | 3 | 0.410 $\mu$s | `2025,SE,FT,Architect,800000,USD,800000,US,0,US,M` |
| `999999` | NOT FOUND | 0 | 0.510 $\mu$s | — |

- **Unsorted File Read Time:** `475.968 ms`
- **BST Build Time (151,445 insertions):** `26.211 ms`
- **BST Search Time (all 5 queries):** `0.0165 ms` (`16.52 µs`)
- **Total Time (read + build + search):** **`504.377 ms` (`0.504 s`)**

---

## 4. Observations & Technical Analysis

1. **Fastest Algorithm — Quick Sort (`57.860 ms`)**:
   - Quick Sort achieved the fastest pure sorting time (`57.860 ms`) because it operates **in-place** with **sequential, cache-friendly memory accesses** during partitioning.
   - Using **Hoare partitioning with median-of-three pivot selection** prevented worst-case $O(n^2)$ behavior despite the dataset containing many duplicate salary values (151,445 records across 13,580 unique salaries).

2. **Heap Sort (`68.945 ms`) & Merge Sort (`121.335 ms`)**:
   - **Heap Sort** came a close second (`68.945 ms`) with strict $O(1)$ extra memory and guaranteed $O(n \log n)$ worst-case complexity, trailing Quick Sort slightly due to non-sequential array jumps (`2i + 1`, `2i + 2`) causing more CPU cache misses.
   - **Merge Sort** (`121.335 ms`) is the only stable $O(n \log n)$ sort in the group, preserving relative order of equal salaries, but took ~2× longer than Quick Sort because every merge step copies elements into auxiliary `tempSalaries` and `tempRows` arrays ($O(n)$ extra memory).

3. **Slowest Algorithm — Bubble Sort (`73,082.561 ms` / `73.08 s`)**:
   - Even with an early-exit `swapped` flag, Bubble Sort was dramatically slower than all other algorithms because it performs up to $\approx \frac{n(n-1)}{2} \approx 1.15 \times 10^{10}$ comparisons **and** swaps adjacent pairs in both `int[] salaries` and `String[] rows` on every inversion.
   - **Selection Sort** (`15,477.944 ms`) outperformed both **Insertion Sort** (`25,326.177 ms`) and **Bubble Sort** (`73,082.561 ms`) on this dataset. Although all three are $O(n^2)$ in comparisons, Selection Sort performs at most $n - 1$ (`151,444`) swaps of `String` references, whereas Insertion Sort and Bubble Sort perform billions of array shifts/swaps.

4. **Binary Search vs. BST Search**:
   - Once loaded in memory, both search methods return results in **tens of microseconds** (`40.29 µs` for 5 Binary Searches including range bounds vs. `16.52 µs` for 5 BST Searches).
   - File I/O (`~475–497 ms`) accounts for over **94%** of total execution time in both programs.
   - **Trade-off:** Binary Search requires a pre-sorted dataset (which costs `~58–121 ms` to sort with an $O(n \log n)$ algorithm if starting from raw data, plus storage of the sorted file), whereas the BST builds directly from the unsorted CSV in **`26.211 ms`** and reaches a natural height of **`31`** (near balanced $\log_2(13580) \approx 13.7$) because salary records appear in varied order across years and roles.

---

## 5. Folder & Deliverable Structure

```text
dsa_project/
├── dataset/
│   └── salaries.csv
├── 01_Bubble_Sort/
│   ├── BubbleSort.java
│   ├── sorted_salaries_bubble.csv
│   └── timing.txt
├── 02_Selection_Sort/
│   ├── SelectionSort.java
│   ├── sorted_salaries_selection.csv
│   └── timing.txt
├── 03_Insertion_Sort/
│   ├── InsertionSort.java
│   ├── sorted_salaries_insertion.csv
│   └── timing.txt
├── 04_Merge_Sort/
│   ├── MergeSort.java
│   ├── sorted_salaries_merge.csv
│   └── timing.txt
├── 05_Quick_Sort/
│   ├── QuickSort.java
│   ├── sorted_salaries_quick.csv
│   └── timing.txt
├── 06_Heap_Sort/
│   ├── HeapSort.java
│   ├── sorted_salaries_heap.csv
│   └── timing.txt
├── 07_Binary_Search/
│   ├── BinarySearch.java
│   └── search_results.txt
├── 08_BST_Search/
│   ├── BSTSearch.java
│   └── bst_results.txt
└── Project_Report.md
```
