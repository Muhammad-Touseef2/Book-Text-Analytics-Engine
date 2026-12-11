import java.util.Scanner;

/**
 * Main.java
 * Main application entry point for the Book Text Analytics Engine.
 * Handles the interactive console menu and user input.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BookAnalyzer analyzer = new BookAnalyzer();

        // Locate and load the book file on startup
        String bookPath = BookAnalyzer.findBookPath();
        if (!analyzer.loadBook(bookPath)) {
            System.out.println("[!] Error: Could not find or load book file at: " + bookPath);
            System.out.println("    Please ensure 'books/mybook.txt' or 'book-1.txt' is present.");
            sc.close();
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    handleTask1(sc, analyzer);
                    break;
                case "2":
                    handleTask2(sc, analyzer);
                    break;
                case "3":
                    handleTask3(sc, analyzer);
                    break;
                case "4":
                    handleTask4(sc, analyzer);
                    break;
                case "5":
                    Benchmark.runBenchmarks(analyzer);
                    break;
                case "6":
                    displayDataStructuresInfo();
                    break;
                case "0":
                    System.out.println("\nExiting Book Text Analytics Engine. Thank you!\n");
                    running = false;
                    break;
                default:
                    System.out.println("\n[!] Invalid option. Please enter a number between 0 and 6.\n");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n========== BOOK TEXT ANALYTICS ENGINE ==========");
        System.out.println("1. Load Book and Display Statistics");
        System.out.println("2. Find Neighboring Words");
        System.out.println("3. Prefix / Auto-Complete Search");
        System.out.println("4. Search Word in Page Range");
        System.out.println("5. Run Performance Benchmark");
        System.out.println("6. Display Data Structure Information");
        System.out.println("0. Exit");
        System.out.println("================================================");
    }

    // -------------------------------------------------------------
    // Task 1: Word Count Statistics & Top N Frequent Words
    // -------------------------------------------------------------
    private static void handleTask1(Scanner sc, BookAnalyzer analyzer) {
        System.out.println("\n------------------------------------------------");
        System.out.println("         TASK 1: BOOK CORPUS STATISTICS         ");
        System.out.println("------------------------------------------------");
        System.out.println("Book Path: " + analyzer.getBookPath());
        System.out.println("Total Lines Processed: " + analyzer.getTotalLines());
        System.out.println("Total Pages (40 lines/page): " + analyzer.getTotalPages());
        System.out.println("Total Word Count (with duplicates): " + analyzer.getTotalWords());
        System.out.println("Total Unique Word Count (vocabulary): " + analyzer.getUniqueWords());

        System.out.print("\nEnter number of top frequent words to display (default 10): ");
        String in = sc.nextLine().trim();
        int n = 10;
        if (!in.isEmpty()) {
            try {
                n = Integer.parseInt(in);
                if (n <= 0) n = 10;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, defaulting to top 10.");
                n = 10;
            }
        }

        DataStructures.WordFreq[] topWords = analyzer.getTopNWords(n);
        System.out.println("\nTop " + topWords.length + " Frequent Words:");
        System.out.printf("%-6s | %-18s | %-12s\n", "Rank", "Word", "Frequency");
        System.out.println("----------------------------------------");
        for (int i = 0; i < topWords.length; i++) {
            System.out.printf("%-6d | %-18s | %-12d\n", (i + 1), topWords[i].word, topWords[i].freq);
        }
    }

    // -------------------------------------------------------------
    // Task 2: Neighboring Words (Bi-grams)
    // -------------------------------------------------------------
    private static void handleTask2(Scanner sc, BookAnalyzer analyzer) {
        System.out.println("\n------------------------------------------------");
        System.out.println("      TASK 2: NEIGHBORING WORDS (BI-GRAMS)      ");
        System.out.println("------------------------------------------------");
        System.out.print("Enter target word: ");
        String word = sc.nextLine().trim();

        if (word.isEmpty()) {
            System.out.println("[!] Word cannot be empty.");
            return;
        }

        DataStructures.WordNeighbors wn = analyzer.getNeighbors(word);
        if (wn == null) {
            System.out.println("[!] Word \"" + word + "\" was not found in the book.");
            return;
        }

        System.out.println("\nResults for word: \"" + wn.word + "\"");
        System.out.println("Total occurrences in text: " + wn.count);

        // Preceding words
        DataStructures.MyList<String> bKeys = wn.before.keys();
        System.out.println("\n--- Words Appearing Directly BEFORE \"" + wn.word + "\" (" + bKeys.size() + " unique) ---");
        int showBefore = Math.min(10, bKeys.size());
        for (int i = 0; i < showBefore; i++) {
            String k = bKeys.get(i);
            System.out.printf("  %2d. %-15s (occurred %d times)\n", (i + 1), "\"" + k + "\"", wn.before.get(k));
        }
        if (bKeys.size() > showBefore) {
            System.out.println("  ... and " + (bKeys.size() - showBefore) + " more preceding words.");
        }

        // Following words
        DataStructures.MyList<String> aKeys = wn.after.keys();
        System.out.println("\n--- Words Appearing Directly AFTER \"" + wn.word + "\" (" + aKeys.size() + " unique) ---");
        int showAfter = Math.min(10, aKeys.size());
        for (int i = 0; i < showAfter; i++) {
            String k = aKeys.get(i);
            System.out.printf("  %2d. %-15s (occurred %d times)\n", (i + 1), "\"" + k + "\"", wn.after.get(k));
        }
        if (aKeys.size() > showAfter) {
            System.out.println("  ... and " + (aKeys.size() - showAfter) + " more following words.");
        }
    }

    // -------------------------------------------------------------
    // Task 3: Prefix / Auto-Complete Search (Trie)
    // -------------------------------------------------------------
    private static void handleTask3(Scanner sc, BookAnalyzer analyzer) {
        System.out.println("\n------------------------------------------------");
        System.out.println("         TASK 3: PREFIX AUTO-COMPLETE (TRIE)    ");
        System.out.println("------------------------------------------------");
        System.out.print("Enter prefix to search for: ");
        String prefix = sc.nextLine().trim();

        if (prefix.isEmpty()) {
            System.out.println("[!] Prefix cannot be empty.");
            return;
        }

        long t1 = System.nanoTime();
        DataStructures.MyList<String> matches = analyzer.getWordsWithPrefix(prefix);
        long t2 = System.nanoTime();
        double elapsedMs = (t2 - t1) / 1e6;

        if (matches.size() == 0) {
            System.out.println("[!] No words found starting with prefix: \"" + prefix + "\"");
            return;
        }

        System.out.printf("\nFound %d unique word(s) starting with \"%s\" in %.4f ms:\n", matches.size(), prefix, elapsedMs);
        int limit = Math.min(25, matches.size());
        for (int i = 0; i < limit; i++) {
            System.out.printf("  [%2d] %s\n", (i + 1), matches.get(i));
        }
        if (matches.size() > limit) {
            System.out.println("  ... and " + (matches.size() - limit) + " more matches.");
        }
    }

    // -------------------------------------------------------------
    // Task 4: Inverted Index & Page Range Retrieval
    // -------------------------------------------------------------
    private static void handleTask4(Scanner sc, BookAnalyzer analyzer) {
        System.out.println("\n------------------------------------------------");
        System.out.println("       TASK 4: PAGE RANGE RETRIEVAL (INDEX)     ");
        System.out.println("------------------------------------------------");
        System.out.println("(Page numbering rule: 40 lines per page. Book has " + analyzer.getTotalPages() + " pages)");

        System.out.print("Enter search word: ");
        String word = sc.nextLine().trim();
        if (word.isEmpty()) {
            System.out.println("[!] Word cannot be empty.");
            return;
        }

        System.out.print("Enter start page: ");
        int startPage;
        try {
            startPage = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid start page.");
            return;
        }

        System.out.print("Enter end page: ");
        int endPage;
        try {
            endPage = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid end page.");
            return;
        }

        if (startPage > endPage) {
            System.out.println("[!] Error: Start page cannot be greater than end page.");
            return;
        }
        if (startPage < 1) startPage = 1;

        long t1 = System.nanoTime();
        DataStructures.MyList<DataStructures.Loc> occurrences = analyzer.searchInPageRange(word, startPage, endPage);
        long t2 = System.nanoTime();
        double elapsedMs = (t2 - t1) / 1e6;

        if (occurrences.size() == 0) {
            System.out.println("\n[!] Word \"" + word + "\" was NOT found between Page " + startPage + " and Page " + endPage + ".");
            if (analyzer.getFreqMap().containsKey(word.toLowerCase().trim())) {
                System.out.println("    (Note: The word DOES exist on other pages of the book).");
            }
            return;
        }

        System.out.printf("\nFound %d occurrence(s) of \"%s\" between Page %d and Page %d in %.4f ms:\n",
                occurrences.size(), word, startPage, endPage, elapsedMs);
        int limit = Math.min(20, occurrences.size());
        for (int i = 0; i < limit; i++) {
            DataStructures.Loc loc = occurrences.get(i);
            System.out.printf("  [%2d] Page %d, Line %d\n", (i + 1), loc.page, loc.line);
        }
        if (occurrences.size() > limit) {
            System.out.println("  ... and " + (occurrences.size() - limit) + " more occurrences in this range.");
        }
    }

    // -------------------------------------------------------------
    // Task 6: Data Structures Overview
    // -------------------------------------------------------------
    private static void displayDataStructuresInfo() {
        System.out.println("\n===============================================================================");
        System.out.println("                   DATA STRUCTURES ARCHITECTURE EXPLANATION                    ");
        System.out.println("===============================================================================");
        System.out.println("1. Dynamic Array (DataStructures.MyList<T>):");
        System.out.println("   - Resizable array that doubles capacity when full.");
        System.out.println("   - Used for token storage, location lists, and search results.");
        System.out.println("   - O(1) amortized append, O(1) random index access.\n");

        System.out.println("2. Hash Table (DataStructures.MyMap<K, V>):");
        System.out.println("   - Separate Chaining using linked list Entry nodes.");
        System.out.println("   - Used for word frequencies, transition mapping, and inverted index.");
        System.out.println("   - O(1) average-case insertion, retrieval, and update.\n");

        System.out.println("3. Adjacency List Graph (DataStructures.WordNeighbors):");
        System.out.println("   - Directed graph where vertices are words and edges are transition counts.");
        System.out.println("   - Maps each word to preceding and following words in O(1) lookup.\n");

        System.out.println("4. Trie / Prefix Tree (DataStructures.Trie):");
        System.out.println("   - 128 ASCII branching tree storing unique words.");
        System.out.println("   - Finds all words starting with prefix in O(L) time (L = prefix length).\n");

        System.out.println("5. Inverted Index (DataStructures.MyMap<String, DataStructures.MyList<Loc>>):");
        System.out.println("   - Maps each word to a list of (Line, Page) occurrence records.");
        System.out.println("   - Resolves page-range queries in memory without reading the book again.");
        System.out.println("===============================================================================\n");
    }
}
