/**
 * DataStructures.java
 * Contains all custom data structures implemented from scratch.
 * No Java Collection framework classes (ArrayList, HashMap, LinkedList) are used.
 */
public class DataStructures {

    /**
     * 1. Dynamic Array: Automatically resizes by doubling capacity when full.
     * Provides O(1) amortized insertion and O(1) random access by index.
     */
    public static class MyList<T> {
        private Object[] arr = new Object[16];
        private int size = 0;

        public void add(T val) {
            if (size == arr.length) {
                Object[] next = new Object[arr.length * 2];
                for (int i = 0; i < size; i++) next[i] = arr[i];
                arr = next;
            }
            arr[size++] = val;
        }

        @SuppressWarnings("unchecked")
        public T get(int i) {
            if (i < 0 || i >= size) {
                throw new IndexOutOfBoundsException("Index: " + i + ", Size: " + size);
            }
            return (T) arr[i];
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return size == 0;
        }
    }

    /**
     * Node for Separate Chaining in the Hash Table.
     */
    public static class Entry<K, V> {
        public K k;
        public V v;
        public Entry<K, V> next;

        public Entry(K k, V v, Entry<K, V> next) {
            this.k = k;
            this.v = v;
            this.next = next;
        }
    }

    /**
     * 2. Hash Table with Separate Chaining:
     * Uses an array of linked list buckets to handle collisions.
     * Provides O(1) average-case insertion, retrieval, and update.
     */
    public static class MyMap<K, V> {
        public Entry<K, V>[] buckets;
        public int size = 0;

        @SuppressWarnings("unchecked")
        public MyMap(int capacity) {
            buckets = (Entry<K, V>[]) new Entry[capacity];
        }

        private int hash(K key) {
            return (key.hashCode() & 0x7fffffff) % buckets.length;
        }

        public void put(K key, V val) {
            int idx = hash(key);
            for (Entry<K, V> e = buckets[idx]; e != null; e = e.next) {
                if (e.k.equals(key)) {
                    e.v = val;
                    return;
                }
            }
            buckets[idx] = new Entry<>(key, val, buckets[idx]);
            size++;
        }

        public V get(K key) {
            int idx = hash(key);
            for (Entry<K, V> e = buckets[idx]; e != null; e = e.next) {
                if (e.k.equals(key)) return e.v;
            }
            return null;
        }

        public boolean containsKey(K key) {
            return get(key) != null;
        }

        public MyList<K> keys() {
            MyList<K> list = new MyList<>();
            for (Entry<K, V> head : buckets) {
                for (Entry<K, V> e = head; e != null; e = e.next) {
                    list.add(e.k);
                }
            }
            return list;
        }
    }

    /**
     * 3. Adjacency List Node for Task 2 (Bi-gram / N-gram transitions):
     * Stores words appearing directly before and after the target word with exact frequencies.
     */
    public static class WordNeighbors {
        public String word;
        public int count = 0;
        public MyMap<String, Integer> before = new MyMap<>(32);
        public MyMap<String, Integer> after = new MyMap<>(32);

        public WordNeighbors(String word) {
            this.word = word;
        }
    }

    /**
     * 4. Trie Node: 128 ASCII child pointers for character branching.
     */
    public static class TrieNode {
        public TrieNode[] next = new TrieNode[128];
        public boolean isWord = false;
        public String word = null;
    }

    /**
     * Trie (Prefix Tree) for Task 3:
     * Enables auto-complete and prefix searches in O(L) time where L is prefix length.
     */
    public static class Trie {
        public TrieNode root = new TrieNode();
        public int count = 0;

        public void insert(String w) {
            if (w == null || w.isEmpty()) return;
            TrieNode curr = root;
            for (int i = 0; i < w.length(); i++) {
                char c = w.charAt(i);
                if (c >= 128) continue;
                if (curr.next[c] == null) curr.next[c] = new TrieNode();
                curr = curr.next[c];
            }
            if (!curr.isWord) {
                curr.isWord = true;
                curr.word = w;
                count++;
            }
        }

        public MyList<String> getWordsWithPrefix(String prefix) {
            MyList<String> res = new MyList<>();
            if (prefix == null) return res;
            TrieNode curr = root;
            for (int i = 0; i < prefix.length(); i++) {
                char c = prefix.charAt(i);
                if (c >= 128 || curr.next[c] == null) return res;
                curr = curr.next[c];
            }
            dfs(curr, res);
            return res;
        }

        private void dfs(TrieNode node, MyList<String> res) {
            if (node == null) return;
            if (node.isWord) res.add(node.word);
            for (TrieNode child : node.next) {
                if (child != null) dfs(child, res);
            }
        }
    }

    /**
     * 5. Occurrence record for Inverted Index (Task 4):
     * Stores line number and simulated page number.
     */
    public static class Loc {
        public int line;
        public int page;

        public Loc(int line, int page) {
            this.line = line;
            this.page = page;
        }
    }

    /**
     * 6. Word and frequency pair used for sorting Top N frequent words (Task 1).
     */
    public static class WordFreq {
        public String word;
        public int freq;

        public WordFreq(String word, int freq) {
            this.word = word;
            this.freq = freq;
        }
    }
}
