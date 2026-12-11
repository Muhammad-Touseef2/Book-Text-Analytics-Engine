import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * BookAnalyzer.java
 * Handles text ingestion, cleaning, tokenization, and implements
 * Tasks 1 through 4 of the Problem-Based Learning (PBL) assignment.
 */
public class BookAnalyzer {

    // Number of lines per simulated page
    public static final int LINES_PER_PAGE = 40;

    // Tokens and parallel line numbers
    private DataStructures.MyList<String> tokens = new DataStructures.MyList<>();
    private DataStructures.MyList<Integer> tokenLines = new DataStructures.MyList<>();

    // Task 1: Word frequency Hash Table
    private DataStructures.MyMap<String, Integer> freqMap = new DataStructures.MyMap<>(16384);

    // Task 2: Bi-gram Adjacency List graph
    private DataStructures.MyMap<String, DataStructures.WordNeighbors> neighborMap = new DataStructures.MyMap<>(16384);

    // Task 3: Prefix Tree (Trie)
    private DataStructures.Trie trie = new DataStructures.Trie();

    // Task 4: Inverted Index mapping word -> List of (line, page) locations
    private DataStructures.MyMap<String, DataStructures.MyList<DataStructures.Loc>> invertedIndex = new DataStructures.MyMap<>(16384);

    private int totalLines = 0;
    private String bookPath = "";

    /**
     * Resolves the path of the book file regardless of whether the program
     * is run from project root, BookTextAnalyticsEngine, or the src/ folder.
     */
    public static String findBookPath() {
        String[] candidatePaths = {
            "books/mybook.txt",
            "../books/mybook.txt",
            "../../books/mybook.txt",
            "BookTextAnalyticsEngine/books/mybook.txt",
            "book-1.txt",
            "../book-1.txt",
            "../../book-1.txt"
        };
        for (String p : candidatePaths) {
            File f = new File(p);
            if (f.exists() && f.isFile()) {
                return f.getAbsolutePath();
            }
        }
        return "books/mybook.txt";
    }

    /**
     * Reads the book using FileReader and BufferedReader, cleans punctuation,
     * converts words to lowercase, and populates all data structures.
     */
    public boolean loadBook(String path) {
        this.bookPath = path;
        tokens = new DataStructures.MyList<>();
        tokenLines = new DataStructures.MyList<>();
        freqMap = new DataStructures.MyMap<>(16384);
        neighborMap = new DataStructures.MyMap<>(16384);
        trie = new DataStructures.Trie();
        invertedIndex = new DataStructures.MyMap<>(16384);
        totalLines = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int lineNum = 0;

            // Step 1: Read line-by-line and clean punctuation
            while ((line = br.readLine()) != null) {
                lineNum++;
                String cleaned = line.replaceAll("[^a-zA-Z0-9]+", " ").toLowerCase().trim();
                if (!cleaned.isEmpty()) {
                    String[] words = cleaned.split("\\s+");
                    for (String w : words) {
                        if (w.length() > 0) {
                            tokens.add(w);
                            tokenLines.add(lineNum);
                        }
                    }
                }
            }
            totalLines = lineNum;

            // Step 2: Populate Hash Tables, Adjacency List, and Inverted Index
            int n = tokens.size();
            for (int i = 0; i < n; i++) {
                String w = tokens.get(i);
                int l = tokenLines.get(i);
                int p = ((l - 1) / LINES_PER_PAGE) + 1;

                // Task 1: Frequency map
                Integer f = freqMap.get(w);
                freqMap.put(w, f == null ? 1 : f + 1);

                // Task 2: Adjacency list bi-gram mapping
                DataStructures.WordNeighbors wn = neighborMap.get(w);
                if (wn == null) {
                    wn = new DataStructures.WordNeighbors(w);
                    neighborMap.put(w, wn);
                }
                wn.count++;

                if (i > 0) {
                    String prev = tokens.get(i - 1);
                    Integer bc = wn.before.get(prev);
                    wn.before.put(prev, bc == null ? 1 : bc + 1);
                }
                if (i < n - 1) {
                    String next = tokens.get(i + 1);
                    Integer ac = wn.after.get(next);
                    wn.after.put(next, ac == null ? 1 : ac + 1);
                }

                // Task 4: Inverted index
                DataStructures.MyList<DataStructures.Loc> locList = invertedIndex.get(w);
                if (locList == null) {
                    locList = new DataStructures.MyList<>();
                    invertedIndex.put(w, locList);
                }
                locList.add(new DataStructures.Loc(l, p));
            }

            // Step 3: Insert unique words into Trie (Task 3)
            DataStructures.MyList<String> uwords = freqMap.keys();
            for (int i = 0; i < uwords.size(); i++) {
                trie.insert(uwords.get(i));
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // ==========================================
    // TASK 1: Word Count & Top N Frequent Words
    // ==========================================
    public int getTotalWords() {
        return tokens.size();
    }

    public int getUniqueWords() {
        return freqMap.size;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public int getTotalPages() {
        return totalLines == 0 ? 0 : ((totalLines - 1) / LINES_PER_PAGE) + 1;
    }

    public String getBookPath() {
        return bookPath;
    }

    public DataStructures.MyMap<String, Integer> getFreqMap() {
        return freqMap;
    }

    public DataStructures.MyList<String> getTokens() {
        return tokens;
    }

    public DataStructures.Trie getTrie() {
        return trie;
    }

    public DataStructures.MyMap<String, DataStructures.MyList<DataStructures.Loc>> getInvertedIndex() {
        return invertedIndex;
    }

    /**
     * Extracts and sorts Top N frequent words using QuickSort descending.
     */
    public DataStructures.WordFreq[] getTopNWords(int n) {
        DataStructures.MyList<String> keys = freqMap.keys();
        DataStructures.WordFreq[] arr = new DataStructures.WordFreq[keys.size()];
        for (int i = 0; i < keys.size(); i++) {
            String w = keys.get(i);
            arr[i] = new DataStructures.WordFreq(w, freqMap.get(w));
        }

        quickSort(arr, 0, arr.length - 1);

        int limit = Math.min(n, arr.length);
        DataStructures.WordFreq[] result = new DataStructures.WordFreq[limit];
        for (int i = 0; i < limit; i++) {
            result[i] = arr[i];
        }
        return result;
    }

    private void quickSort(DataStructures.WordFreq[] a, int low, int high) {
        if (low < high) {
            int p = partition(a, low, high);
            quickSort(a, low, p - 1);
            quickSort(a, p + 1, high);
        }
    }

    private int partition(DataStructures.WordFreq[] a, int low, int high) {
        int pivot = a[high].freq;
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (a[j].freq >= pivot) {
                i++;
                DataStructures.WordFreq t = a[i]; a[i] = a[j]; a[j] = t;
            }
        }
        DataStructures.WordFreq t = a[i + 1]; a[i + 1] = a[high]; a[high] = t;
        return i + 1;
    }

    // ==========================================
    // TASK 2: Neighboring Words (Bi-gram Mapping)
    // ==========================================
    /**
     * Explicit Task 2 method: returns the WordNeighbors node for a target word,
     * or null if the word does not exist in the book.
     */
    public DataStructures.WordNeighbors getNeighbors(String word) {
        if (word == null) return null;
        return neighborMap.get(word.toLowerCase().trim());
    }

    // ==========================================
    // TASK 3: Prefix Auto-Complete (Trie)
    // ==========================================
    /**
     * Explicit Task 3 method: finds all unique words starting with the prefix.
     */
    public DataStructures.MyList<String> getWordsWithPrefix(String prefix) {
        if (prefix == null) return new DataStructures.MyList<>();
        return trie.getWordsWithPrefix(prefix.toLowerCase().trim());
    }

    // ==========================================
    // TASK 4: Inverted Index Page Range Retrieval
    // ==========================================
    /**
     * Explicit Task 4 method: queries the Inverted Index for occurrences
     * of a word within [startPage, endPage] without rescanning the raw file.
     */
    public DataStructures.MyList<DataStructures.Loc> searchInPageRange(String word, int startPage, int endPage) {
        DataStructures.MyList<DataStructures.Loc> matches = new DataStructures.MyList<>();
        if (word == null || startPage > endPage || endPage < 1) {
            return matches;
        }

        DataStructures.MyList<DataStructures.Loc> locs = invertedIndex.get(word.toLowerCase().trim());
        if (locs == null) {
            return matches;
        }

        for (int i = 0; i < locs.size(); i++) {
            DataStructures.Loc loc = locs.get(i);
            if (loc.page >= startPage && loc.page <= endPage) {
                matches.add(loc);
            }
        }
        return matches;
    }
}
