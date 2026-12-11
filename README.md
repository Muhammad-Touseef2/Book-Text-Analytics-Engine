# Book Text Analytics Engine – DSA PBL Project

A clean, modular, and beginner-friendly text analytics engine implemented in **4 separate Java classes**, designed specifically for easy explanation in university vivas while fulfilling **100% of the PBL PDF requirements**.

All core data structures (Dynamic Array, Separate Chaining Hash Table, Adjacency List Graph, Trie / Prefix Tree, and Inverted Index) are **implemented completely from scratch** without using Java's built-in collection classes.

---

## 📁 Project Structure

```text
BookTextAnalyticsEngine/
│
├── src/
│   ├── Main.java              <- Menu display, user input & program coordination
│   ├── BookAnalyzer.java      <- Text loading, cleaning & Tasks 1, 2, 3, 4
│   ├── DataStructures.java    <- All custom DSA structures built from scratch
│   └── Benchmark.java         <- Task 5: Time, memory & complexity benchmarking
│
├── books/
│   └── mybook.txt             <- Actual dataset (Mary Shelley's Frankenstein)
│
└── README.md                  <- Setup instructions & commands
```

---

## 📚 Dataset Used

- **Book Title**: *Frankenstein; or, the Modern Prometheus* by Mary Wollstonecraft Shelley
- **File**: `books/mybook.txt`
- **Total Lines**: 6,579 lines
- **Total Words**: 75,394 words
- **Unique Vocabulary**: 7,013 distinct words
- **Pages**: 165 pages (defined consistently at 40 lines per page)

---

## ✨ Key Features

- Total word and unique vocabulary counting.
- Top N most frequent words using QuickSort.
- Previous and next word relationship analysis.
- Prefix-based word autocomplete using Trie.
- Word searching within a specific page range using Inverted Index.
- Runtime and memory benchmarking.
- Comparison of Trie prefix search vs. linear array search.
- Comparison of Inverted Index search vs. raw text file scanning.
- Time and space complexity analysis.

---

## 💻 Compilation & Execution (Windows CMD)

Open the terminal in the project root directory (`BookTextAnalyticsEngine`).

**Step 1: Create the bin directory**

```cmd
if not exist bin mkdir bin
```

**Step 2: Compile the Java files**

```cmd
javac -d bin src\*.java
```

**Step 3: Run the project**

```cmd
java -cp bin Main
```

**Note:** Make sure Java JDK is installed and configured on your system before running these commands.

---

## 📋 Responsibilities of Each Class

1. **`Main.java`**:
   - Manages the interactive console menu (Options 1–6, and 0 to exit).
   - Handles user input via `Scanner` and validates choices.
   - Delegates work to `BookAnalyzer` and `Benchmark`.

2. **`BookAnalyzer.java`**:
   - Ingests `mybook.txt` using `FileReader` and `BufferedReader`.
   - Cleans punctuation (`[^a-zA-Z0-9]+`) and normalizes words to lowercase.
   - **Task 1**: Calculates total word count, unique words, and Top $N$ frequent words (QuickSort).
   - **Task 2**: `getNeighbors(String word)` retrieves preceding and following words with transition counts.
   - **Task 3**: `getWordsWithPrefix(String prefix)` queries the Trie for auto-complete matches.
   - **Task 4**: `searchInPageRange(word, startPage, endPage)` queries the Inverted Index in-memory without rescanning the disk file.

3. **`DataStructures.java`**:
   - `MyList<T>`: Dynamic Array with capacity doubling.
   - `MyMap<K, V>` & `Entry<K, V>`: Hash Table with Separate Chaining.
   - `WordNeighbors`: Adjacency List node with before/after transition frequency maps.
   - `TrieNode` & `Trie`: Multi-way 128-branching prefix tree.
   - `Loc`: Occurrence node storing `(line, page)`.
   - `WordFreq`: Structure for sorting top frequent words.

4. **`Benchmark.java`**:
   - **Task 5**: Measures runtime with `System.nanoTime()` and memory with `Runtime.getRuntime()`.
   - Benchmarks book parsing and data structure population.
   - Compares Trie prefix search vs. linear array search.
   - Compares Inverted Index search vs. raw text file scanning.
   - Formats asymptotic time and space complexity table and notes memory limitations.

---

## 👨‍💻 Author

**Muhammad Touseef**

Software Engineering Student

3rd Semester – Data Structures & Algorithms Project
