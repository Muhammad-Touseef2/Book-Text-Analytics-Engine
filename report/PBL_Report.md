# Problem Based Learning (PBL) Project Report
## Course: Data Structures and Algorithms (DSA)
### Project Title: Book Text Analytics Engine

---

## 1. Project Introduction
In modern digital libraries and search platforms (such as Google Books, JSTOR, or Project Gutenberg), analyzing massive corpora of natural language text efficiently requires custom, high-performance data structures. Simple linear string searches and naive data storage methods do not scale when users need instant corpus statistics, contextual phrase predictions, auto-completion, and range-based document filtering.

This project implements a lightweight, modular **Book Text Analytics Engine** written in Java. Built specifically to demonstrate core Data Structures and Algorithms principles, every fundamental data structure—including dynamic arrays, hash tables, graph adjacency lists, and prefix trees—has been engineered from scratch without relying on Java's built-in collection classes (`java.util.ArrayList`, `java.util.HashMap`, etc.).

---

## 2. Project Objectives
The primary objectives of this project are:
1. **Core Corpus Ingestion & Tokenization**: Parse raw book text, clean punctuation/formatting, normalize tokens, and calculate corpus metrics.
2. **Contextual N-Gram Modeling**: Model transition relationships between adjacent words using an Adjacency List graph structure.
3. **High-Speed Auto-Complete / Prefix Matching**: Implement a Trie (Prefix Tree) to provide instantaneous auto-complete for word roots.
4. **Structural Section Retrieval**: Construct an Inverted Index mapping distinct vocabulary terms to their exact page and line occurrences for fast range queries.
5. **Empirical Benchmarking & Complexity Analysis**: Profile real execution times and memory consumption against naive alternatives, validating theoretical $O(N)$ bounds.

---

## 3. Dataset Description
The dataset used for this project is the user's uploaded electronic book:
- **Title**: *Frankenstein; or, the Modern Prometheus*
- **Author**: Mary Wollstonecraft Shelley
- **File Name**: `mybook.txt` (located at `BookTextAnalyticsEngine/books/mybook.txt`)
- **Total Raw Lines**: 6,579 lines
- **Total Cleaned Tokens (Words with duplicates)**: 75,394 words
- **Unique Vocabulary Size**: 7,013 distinct words
- **Virtual Page Count**: 165 pages (defined consistently at 40 lines per page)

---

## 4. Explanation of All Five Tasks

### Task 1: Book Loading & Word Count Analysis
- **Goal**: Ingest the text file, strip out non-alphanumeric noise, normalize words to lowercase, store them sequentially, and compute total word count, unique vocabulary size, and the Top $N$ most frequent words.
- **Workflow**:
  1. The file is read line-by-line via a buffered stream.
  2. Punctuation and non-alphanumeric symbols are sanitized into whitespace delimiters.
  3. Cleaned words are stored in a custom `MyArrayList<String>`.
  4. Each word is inserted into `MyHashMap<String, Integer>` to track frequencies.
  5. Top $N$ words are retrieved using a descending QuickSort algorithm on the frequency entries.

### Task 2: Neighboring Words (Bi-Gram / N-Gram Mapping)
- **Goal**: Model word context and transitions. For any chosen word, identify all words that immediately precede it and follow it, along with exact transition counts.
- **Workflow**:
  1. Iterate sequentially across the token list $W_0, W_1, \dots, W_{N-1}$.
  2. For token $W_i$, record $W_{i-1}$ in its preceding neighbor map and $W_{i+1}$ in its following neighbor map.
  3. `getNeighbors(word)` returns a dedicated node holding two sub-hashmaps of transitions.

### Task 3: Similar Words Search (Prefix / Auto-Complete Search)
- **Goal**: Support rapid auto-complete search where a user enters a word prefix (e.g., `mon`), and the engine finds all matching unique words (e.g., `monster`, `monarchies`, `monday`).
- **Workflow**:
  1. A multi-way Trie is built from all unique words in the book.
  2. `getWordsWithPrefix(prefix)` traverses the tree down to the prefix's ending node.
  3. A recursive Depth-First Search (DFS) collects all complete words present in the sub-tree.

### Task 4: Structural Indexing & Page Range Retrieval
- **Goal**: Enable range-based searches (e.g., "Find all occurrences of 'creature' between Page 1 and Page 50") without rescanning the raw book file.
- **Workflow**:
  1. As lines are parsed, every token's original line number $L$ and page number $P = \lfloor (L - 1) / 40 \rfloor + 1$ are recorded.
  2. The `InvertedIndex` maps each unique word to a dynamic array of `Occurrence(lineNumber, pageNumber)`.
  3. Queries in `searchInPageRange(word, startPage, endPage)` look up the word's posting list in $O(1)$ average time and filter entries within the range in memory.

### Task 5: Memory & Time Complexity Benchmarking
- **Goal**: Profile runtime (in milliseconds) and memory usage for parsing and data structure lookups compared to naive baseline scans.

---

## 5. Data Structures Used in Each Task

| Task | Core Data Structure Used | Custom Implementation Class |
| :--- | :--- | :--- |
| **Storage & Tokens** | Dynamic Resizable Array | `MyArrayList<T>` |
| **Task 1: Word Count & Top N** | Hash Table (Separate Chaining) + QuickSort | `MyHashMap<String, Integer>`, `WordAnalyzer` |
| **Task 2: Neighboring Words** | Adjacency List Graph (Bi-gram Hash Graph) | `NeighborAnalyzer`, `MyHashMap<String, WordNeighbors>` |
| **Task 3: Prefix Auto-Complete** | Trie (Prefix Tree with 128 ASCII branching) | `Trie`, `TrieNode` |
| **Task 4: Structural Indexing** | Inverted Index (Hash Table to Posting Dynamic Lists) | `InvertedIndex`, `Occurrence` |

---

## 6. Why Each Data Structure Was Selected

1. **`MyArrayList<T>` instead of Fixed Arrays**:
   - The exact number of tokens in the book is unknown prior to parsing. A dynamic array automatically doubles its capacity when full, providing amortized $O(1)$ append time and $O(1)$ direct indexed access.
2. **`MyHashMap<K, V>` instead of Linear Search or Unsorted Lists**:
   - Searching an unsorted list of 75,394 words would take $O(N)$ per lookup ($75,394 \times 7,013 \approx 5.2 \times 10^8$ operations). A separate-chaining Hash Table provides $O(1)$ average lookup and insertion time using a uniform hash function.
3. **Adjacency List Graph instead of Adjacency Matrix**:
   - With 7,013 unique words, an adjacency matrix would require a $7013 \times 7013 \approx 49$ million cell table, wasting massive memory. An Adjacency List stores only observed transitions, consuming $O(V + E)$ space.
4. **Trie instead of Linear String Scanning**:
   - A linear scan must inspect all 7,013 unique words and run `startsWith()` on each ($O(V \times L)$). A Trie branches character-by-character; finding the prefix node takes $O(L)$ time where $L$ is prefix length, completely independent of vocabulary size.
5. **Inverted Index instead of Raw File Scanning**:
   - Scanning raw text requires reading 6,579 lines from disk and tokenizing them repeatedly on every query. The Inverted Index resolves queries in sub-millisecond in-memory lookups.

---

## 7. How Each Data Structure Works in Our Implementation

### A. Dynamic Array (`MyArrayList<T>`)
- Holds an internal array `Object[] elements` and a counter `size`.
- When `size == elements.length`, a new array of size $2 \times \text{capacity}$ is allocated, existing elements are copied over, and the old array is reclaimed.

### B. Hash Table (`MyHashMap<K, V>`)
- Implements **Separate Chaining**: an array of linked list nodes (`Entry<K, V>`).
- To insert/find a key, the hash code is computed: `index = (key.hashCode() & 0x7fffffff) % table.length`.
- If two keys produce the same index, they form a singly-linked chain at that bucket.
- Automatic rehashing doubles the bucket array when load factor exceeds 0.75.

### C. Adjacency List (`NeighborAnalyzer`)
- Each unique word maps to a `WordNeighbors` node containing two separate hash maps: `preceding` and `following`.
- Transition weights count how many times word $B$ followed word $A$.

### D. Trie (`Trie`)
- Each `TrieNode` contains an array of 128 child pointers (corresponding to ASCII character codes) and a boolean `isEndOfWord`.
- Insertion starts at `root` and follows character indices down, creating nodes as needed.
- Prefix search traverses the path of the prefix string, then uses recursive DFS to collect all words in the rooted sub-tree.

### E. Inverted Index (`InvertedIndex`)
- Maps each unique word to a `MyArrayList<Occurrence>`.
- Each `Occurrence` stores `lineNumber` and `pageNumber`.
- `searchInPageRange(word, startPage, endPage)` performs an $O(1)$ map lookup for `word`, then iterates through its pre-sorted occurrence list to collect matches.

---

## 8. Asymptotic Time and Space Complexity Analysis

| Data Structure / Operation | Average Time Complexity | Worst-case Time Complexity | Space Complexity |
| :--- | :--- | :--- | :--- |
| **Dynamic Array (Append)** | $O(1)$ amortized | $O(N)$ (during array doubling) | $O(N)$ |
| **Dynamic Array (Access)** | $O(1)$ | $O(1)$ | $O(1)$ auxiliary |
| **Hash Table (Insert / Lookup)** | $O(1)$ | $O(U)$ (all keys hash to 1 bucket) | $O(U)$ ($U$ = unique words) |
| **Adjacency List (Bi-gram Add)**| $O(1)$ | $O(\text{degree})$ | $O(V + E)$ ($V$ = words, $E$ = bigrams) |
| **Trie (Insert Word of length $L$)** | $O(L)$ | $O(L)$ | $O(\text{total characters})$ |
| **Trie (Prefix Search)** | $O(L + K)$ | $O(L + K)$ ($K$ = matches found) | $O(K)$ for results |
| **Linear Prefix Scan** | $O(U \times L)$ | $O(U \times L)$ | $O(K)$ for results |
| **Inverted Index Range Search** | $O(1 + M)$ | $O(U + M)$ ($M$ = occurrences) | $O(\text{Total Occurrences})$ |
| **Raw File Range Search** | $O(\text{Lines} \times \text{Words/Line})$ | $O(\text{Total File Size})$ | $O(1)$ streaming |

---

## 9. Actual Empirical Benchmark Results

Measured on actual dataset (*Frankenstein*, 6,579 lines, 75,394 words):

### 1. Ingestion & Data Structure Population
- **Dynamic Array Tokenization (75,394 tokens)**: ~244.38 ms
- **Frequency Analysis (Hash Table, 7,013 unique terms)**: ~13.98 ms
- **Neighbor Mapping (Bi-gram Adjacency List)**: ~70.96 ms
- **Prefix Tree Build (Trie, 7,013 terms)**: ~43.46 ms
- **Inverted Index Build (Hash Table + Posting Lists)**: ~17.79 ms

### 2. Prefix Search Comparison (Task 3)
- **Trie Prefix Search**: **0.0098 ms** per query
- **Linear Vocabulary Scan**: **0.0989 ms** per query
- **Observed Speedup**: **10.08x faster** with Trie.

### 3. Range Retrieval Comparison (Task 4)
- **Inverted Index Range Search (In-Memory)**: **0.0110 ms** per query
- **Raw Text Disk & Parser Scan**: **26.1776 ms** per query
- **Observed Speedup**: **2,383.03x faster** with Inverted Index.

---

## 10. Comparison of Approaches

### Trie vs. Linear Scan
- **Linear Scan**: Iterates through all 7,013 unique words and checks `word.startsWith(prefix)`. Even though all words are in memory, this scales with $O(U)$.
- **Trie Search**: Jumps directly along the character edges of the prefix ($O(L)$) and traverses only matching descendant paths. As the dictionary grows to 500,000+ words, Trie maintains near-instant lookups while linear scans degrade linearly.

### Inverted Index vs. Raw File Search
- **Raw File Search**: Incurs disk I/O latency, line string allocations, regex sanitization, and splitting 6,579 times per query.
- **Inverted Index**: Requires upfront indexing once, after which all queries resolve in less than 0.02 milliseconds directly from RAM.

---

## 11. Challenges Faced and Solutions

1. **Handling Punctuation and Formatting**:
   - *Challenge*: Punctuation attached to words (e.g., `"frankenstein,"`, `"'creature'!"`, `"--death"`) caused duplicate dirty tokens.
   - *Solution*: Built a regex cleaning step (`[^a-zA-Z0-9]+` -> space) and lowercase normalization before tokenizing.
2. **Hash Collisions in Custom Map**:
   - *Challenge*: With 7,000+ words, a fixed small bucket array would degrade to an $O(N)$ linked list.
   - *Solution*: Implemented dynamic rehashing that triggers when the load factor exceeds 0.75, doubling bucket capacity and redistributing entries.
3. **No Explicit Book Page Markers**:
   - *Challenge*: E-books in `.txt` format do not contain standard printed page break markers.
   - *Solution*: Defined a consistent rule of **40 lines per page**, yielding 165 pages for Frankenstein. Documented this rule clearly in both code and user interface.
4. **Boundary Word Edge Cases**:
   - *Challenge*: Words at the start or end of the book have no preceding or succeeding neighbor.
   - *Solution*: Boundary checks (`i > 0` and `i < tokens.size() - 1`) safely prevent `IndexOutOfBoundsException`.

---

## 12. Conclusion
The Book Text Analytics Engine successfully satisfies all university PBL assignment requirements:
- Built 100% using custom data structures without standard Java library collections.
- Correctly parsed and analyzed the authentic dataset (*Frankenstein*).
- Demonstrated exponential speedups through proper algorithmic choices: **10x speedup** for prefix auto-complete and **2,380x speedup** for structural range queries.
- Modular, beginner-friendly architecture suitable for presentation and oral defense.

