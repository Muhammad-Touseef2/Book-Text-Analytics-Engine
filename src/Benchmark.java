import java.io.BufferedReader;
import java.io.FileReader;

/**
 * Benchmark.java
 * Implements Task 5: Memory & Time Complexity Benchmarking.
 * 
 * Compares:
 * 1. Initial text parsing and data structure population.
 * 2. Trie prefix search vs. linear array scan.
 * 3. Inverted index in-memory search vs. raw text file scanning.
 * Displays asymptotic time and space complexity analysis.
 */
public class Benchmark {

    public static void runBenchmarks(BookAnalyzer analyzer) {
        System.out.println("\n=======================================================");
        System.out.println("          TASK 5: PERFORMANCE BENCHMARKING            ");
        System.out.println("=======================================================");

        String bookPath = analyzer.getBookPath();

        // 1. Text Parsing & Structure Population Benchmark
        long t0 = System.nanoTime();
        BookAnalyzer testAnalyzer = new BookAnalyzer();
        testAnalyzer.loadBook(bookPath);
        long t1 = System.nanoTime();
        double loadTimeMs = (t1 - t0) / 1e6;

        Runtime rt = Runtime.getRuntime();
        rt.gc();
        double memUsedKB = (rt.totalMemory() - rt.freeMemory()) / 1024.0;

        System.out.println("\n1. Text Parsing & Structure Population (Tasks 1 & 2):");
        System.out.printf("   Time: %.2f ms | Memory: %.2f KB\n", loadTimeMs, memUsedKB);
        System.out.println("   Tokens: " + testAnalyzer.getTotalWords() + " | Unique Words: " + testAnalyzer.getUniqueWords());

        // 2. Trie vs. Linear Search Benchmark (Task 3)
        String[] testPrefixes = {"mon", "crea", "sci", "dan"};
        int prefixIterations = 500;

        // Trie Search
        long trieStart = System.nanoTime();
        for (int i = 0; i < prefixIterations; i++) {
            for (String p : testPrefixes) {
                analyzer.getWordsWithPrefix(p);
            }
        }
        double trieTotalMs = (System.nanoTime() - trieStart) / 1e6;

        // Linear Search
        DataStructures.MyList<String> uwords = analyzer.getFreqMap().keys();
        long linearStart = System.nanoTime();
        for (int i = 0; i < prefixIterations; i++) {
            for (String p : testPrefixes) {
                DataStructures.MyList<String> matches = new DataStructures.MyList<>();
                for (int j = 0; j < uwords.size(); j++) {
                    if (uwords.get(j).startsWith(p)) {
                        matches.add(uwords.get(j));
                    }
                }
            }
        }
        double linearTotalMs = (System.nanoTime() - linearStart) / 1e6;

        int totalQueries = prefixIterations * testPrefixes.length;
        double trieAvgMs = trieTotalMs / totalQueries;
        double linearAvgMs = linearTotalMs / totalQueries;
        double prefixSpeedup = linearTotalMs / Math.max(0.01, trieTotalMs);

        System.out.println("\n2. Prefix Search (Task 3):");
        System.out.printf("   Trie Search  : %.4f ms per query\n", trieAvgMs);
        System.out.printf("   Linear Scan  : %.4f ms per query (%.2fx slower)\n", linearAvgMs, prefixSpeedup);

        // 3. Inverted Index vs. Raw File Search Benchmark (Task 4)
        String queryWord = "frankenstein";
        int rangeStart = 1;
        int rangeEnd = 50;
        int queryIterations = 20;

        // Inverted Index Search
        long indexStart = System.nanoTime();
        for (int i = 0; i < queryIterations; i++) {
            analyzer.searchInPageRange(queryWord, rangeStart, rangeEnd);
        }
        double indexTotalMs = (System.nanoTime() - indexStart) / 1e6;

        // Raw File Search
        long rawStart = System.nanoTime();
        for (int i = 0; i < queryIterations; i++) {
            try (BufferedReader br = new BufferedReader(new FileReader(bookPath))) {
                String line;
                int lineNum = 0;
                while ((line = br.readLine()) != null) {
                    lineNum++;
                    int p = ((lineNum - 1) / BookAnalyzer.LINES_PER_PAGE) + 1;
                    if (p > rangeEnd) break;
                    if (p >= rangeStart) {
                        String cleaned = line.replaceAll("[^a-zA-Z0-9]+", " ").toLowerCase().trim();
                        if (!cleaned.isEmpty()) {
                            String[] words = cleaned.split("\\s+");
                            for (String w : words) {
                                if (w.equals(queryWord)) {}
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        double rawTotalMs = (System.nanoTime() - rawStart) / 1e6;

        double indexAvgMs = indexTotalMs / queryIterations;
        double rawAvgMs = rawTotalMs / queryIterations;
        double rangeSpeedup = rawTotalMs / Math.max(0.01, indexTotalMs);

        System.out.println("\n3. Page Range Search (Task 4):");
        System.out.printf("   Inverted Index : %.4f ms per query\n", indexAvgMs);
        System.out.printf("   Raw File Scan  : %.4f ms per query (%.2fx slower)\n", rawAvgMs, rangeSpeedup);

        // Measurement Limitations Explanation
        System.out.println("\n* Memory Measurement Limitations:");
        System.out.println("  Measured using JVM Runtime.getRuntime().freeMemory(). Actual memory may");
        System.out.println("  vary due to Java garbage collection cycles, heap resizing, and 64-bit JVM");
        System.out.println("  object header alignment overhead.");

        // Asymptotic Complexity Table
        printComplexityTable();
    }

    public static void printComplexityTable() {
        System.out.println("\n===============================================================================");
        System.out.println("                       ASYMPTOTIC COMPLEXITY ANALYSIS                         ");
        System.out.println("===============================================================================");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Data Structure", "Average Time", "Worst Time", "Space Complexity");
        System.out.println("-------------------------------------------------------------------------------");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Dynamic Array", "O(1) append", "O(N) resize", "O(N)");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Hash Table", "O(1) lookup", "O(U) clash", "O(U) [U=unique]");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Adjacency List", "O(1) neighbor", "O(deg) scan", "O(V + E) [bigrams]");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Trie", "O(L) [L=len]", "O(L)", "O(Total Chars)");
        System.out.printf("%-18s | %-14s | %-14s | %-16s\n", "Inverted Index", "O(1 + K)", "O(U + K)", "O(Occurrences)");
        System.out.println("===============================================================================\n");
    }
}
