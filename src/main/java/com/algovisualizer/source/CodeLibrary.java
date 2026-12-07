package com.algovisualizer.source;

/**
 * Kode Java yang ditampilkan di panel "Java Code Tracer" beserta konstanta nomor
 * barisnya. Konstanta ini WAJIB sinkron dengan isi string kode di bawah, karena
 * activeLine di setiap snapshot mengacu ke nomor baris di sini.
 */
public final class CodeLibrary {

    private CodeLibrary() {
    }

    /** 14 baris. Lihat konstanta Line di bawah untuk pemetaannya. */
    public static final String INSERTION_SORT = String.join("\n",
            "public static void insertionSort(int[] arr) {",   // 1
            "    int n = arr.length;",                          // 2
            "    for (int i = 1; i < n; i++) {",                 // 3
            "        int key = arr[i];",                         // 4
            "        int j = i - 1;",                            // 5
            "",                                                  // 6
            "        while (j >= 0 && arr[j] > key) {",          // 7
            "            arr[j + 1] = arr[j];",                  // 8
            "            arr[j] = key;",                         // 9
            "            j--;",                                  // 10
            "        }",                                         // 11
            "        arr[j + 1] = key;",                         // 12
            "    }",                                             // 13
            "}"                                                  // 14
    );

    /** 38 baris. Kode Menu 2 (Set / Himpunan) - array manual, tanpa library. */
    public static final String SET_BUILD = String.join("\n",
            "class ManualSet {",                                                // 1
            "    String[] data = new String[100];",                             // 2
            "    int size = 0;",                                                // 3
            "",                                                                 // 4
            "    boolean contains(String value) {",                             // 5
            "        for (int i = 0; i < size; i++) {",                         // 6
            "            if (data[i].equals(value)) {",                         // 7
            "                return true;",                                     // 8
            "            }",                                                    // 9
            "        }",                                                        // 10
            "        return false;",                                            // 11
            "    }",                                                            // 12
            "",                                                                 // 13
            "    void add(String value) {",                                     // 14
            "        data[size] = value;",                                      // 15
            "        size++;",                                                  // 16
            "    }",                                                            // 17
            "",                                                                 // 18
            "    void buildSet(String[] queue) {",                              // 19
            "        List<String> rejected = new ArrayList<>();",               // 20
            "        for (String item : queue) {",                              // 21
            "            if (contains(item)) {",                               // 22
            "                rejected.add(item);",                             // 23
            "            } else {",                                             // 24
            "                add(item);",                                       // 25
            "            }",                                                    // 26
            "        }",                                                        // 27
            "        printResult(rejected);",                                   // 28
            "    }",                                                            // 29
            "",                                                                 // 30
            "    void printResult(List<String> rejected) {",                    // 31
            "        System.out.print(\"SET = \");",                            // 32
            "        for (int i = 0; i < size; i++) {",                         // 33
            "            System.out.print(data[i] + \" \");",                   // 34
            "        }",                                                        // 35
            "        System.out.println(\"| DITOLAK = \" + rejected);",          // 36
            "    }",                                                            // 37
            "}"                                                                 // 38
    );

    /** Nomor baris kode Set / Himpunan di atas. */
    public static final class SetDemo {
        public static final int INIT_DATA = 2;
        public static final int INIT_REJECTED = 20;
        public static final int FOR_EACH = 21;
        public static final int CONTAINS = 22;
        public static final int CONTAINS_LOOP = 6;
        public static final int CONTAINS_MATCH = 7;
        public static final int REJECT = 23;
        public static final int ADD = 25;
        public static final int ADD_STORE = 15;
        public static final int DONE = 36;

        private SetDemo() {
        }
    }

    /** 35 baris. Kode Menu 3 (Singly Linked List). */
    public static final String LINKED_LIST = String.join("\n",
            "class LinkedList {",                          // 1
            "    Node head = null;",                       // 2
            "",                                            // 3
            "    void insertLast(int value) {",            // 4
            "        Node newNode = new Node(value);",     // 5
            "        if (head == null) {",                 // 6
            "            head = newNode;",                 // 7
            "            return;",                         // 8
            "        }",                                   // 9
            "        Node curr = head;",                   // 10
            "        while (curr.next != null) {",         // 11
            "            curr = curr.next;",               // 12
            "        }",                                   // 13
            "        curr.next = newNode;",                // 14
            "    }",                                       // 15
            "",                                            // 16
            "    void insertFirst(int value) {",           // 17
            "        Node newNode = new Node(value);",     // 18
            "        newNode.next = head;",                // 19
            "        head = newNode;",                     // 20
            "    }",                                       // 21
            "",                                            // 22
            "    void deleteLast() {",                     // 23
            "        if (head == null) return;",           // 24
            "        if (head.next == null) {",            // 25
            "            head = null;",                    // 26
            "            return;",                         // 27
            "        }",                                   // 28
            "        Node curr = head;",                   // 29
            "        while (curr.next.next != null) {",    // 30
            "            curr = curr.next;",               // 31
            "        }",                                   // 32
            "        curr.next = null;",                   // 33
            "    }",                                       // 34
            "}"                                            // 35
    );

    /** Nomor baris kode Singly Linked List di atas. */
    public static final class LinkedListDemo {
        public static final int INIT = 2;

        public static final int LAST_NEW = 5;
        public static final int LAST_EMPTY = 6;
        public static final int LAST_HEAD = 7;
        public static final int LAST_CURR = 10;
        public static final int LAST_WHILE = 11;
        public static final int LAST_ADVANCE = 12;
        public static final int LAST_LINK = 14;

        public static final int FIRST_NEW = 18;
        public static final int FIRST_LINK = 19;
        public static final int FIRST_HEAD = 20;

        public static final int DEL_EMPTY = 24;
        public static final int DEL_ONLY = 25;
        public static final int DEL_HEAD_NULL = 26;
        public static final int DEL_CURR = 29;
        public static final int DEL_WHILE = 30;
        public static final int DEL_ADVANCE = 31;
        public static final int DEL_UNLINK = 33;

        public static final int DONE = 35;

        private LinkedListDemo() {
        }
    }

    /** 26 baris. Kode Menu 6 (Graf BFS - Queue + Visited). */
    public static final String GRAPH_BFS = String.join("\n",
            "class GraphBFS {",                                              // 1
            "    Map<String, List<String>> adj = new HashMap<>();",           // 2
            "    Queue<String> queue = new LinkedList<>();",                  // 3
            "    Set<String> visited = new HashSet<>();",                     // 4
            "    List<String> order = new ArrayList<>();",                    // 5
            "",                                                                // 6
            "    void addEdge(String a, String b) {",                          // 7
            "        adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);",  // 8
            "        adj.computeIfAbsent(b, k -> new ArrayList<>()).add(a);",  // 9
            "    }",                                                           // 10
            "",                                                                // 11
            "    void bfs(String start) {",                                    // 12
            "        queue.add(start);",                                       // 13
            "        visited.add(start);",                                     // 14
            "        while (!queue.isEmpty()) {",                              // 15
            "            String curr = queue.poll();",                         // 16
            "            order.add(curr);",                                    // 17
            "            for (String next : adj.get(curr)) {",                 // 18
            "                if (!visited.contains(next)) {",                  // 19
            "                    visited.add(next);",                          // 20
            "                    queue.add(next);",                            // 21
            "                }",                                               // 22
            "            }",                                                   // 23
            "        }",                                                       // 24
            "    }",                                                           // 25
            "}"                                                                // 26
    );

    /** Nomor baris kode Graf BFS di atas. */
    public static final class GraphBfsDemo {
        public static final int INIT = 8;

        public static final int START_QUEUE = 13;
        public static final int START_VISIT = 14;

        public static final int POLL = 16;
        public static final int ORDER = 17;

        public static final int CHECK = 19;
        public static final int VISIT = 20;
        public static final int ENQUEUE = 21;

        public static final int DONE = 25;

        private GraphBfsDemo() {
        }
    }

    /** 51 baris. Kode Menu 5 (Hash Table - Separate Chaining). */
    public static final String HASH_TABLE = String.join("\n",
            "class HashTable {",                                       // 1
            "    class Node {",                                        // 2
            "        int key;",                                        // 3
            "        Node next;",                                      // 4
            "",                                                        // 5
            "        Node(int key) {",                                 // 6
            "            this.key = key;",                             // 7
            "        }",                                               // 8
            "    }",                                                   // 9
            "",                                                        // 10
            "    Node[] table = new Node[7];",                         // 11
            "    int collisions = 0;",                                 // 12
            "",                                                        // 13
            "    void insert(int key) {",                              // 14
            "        int index = key % 7;",                            // 15
            "        Node node = new Node(key);",                      // 16
            "        if (table[index] == null) {",                     // 17
            "            table[index] = node;",                        // 18
            "        } else {",                                        // 19
            "            collisions++;",                               // 20
            "            Node curr = table[index];",                   // 21
            "            while (curr.next != null) {",                 // 22
            "                curr = curr.next;",                       // 23
            "            }",                                            // 24
            "            curr.next = node;",                           // 25
            "        }",                                                // 26
            "    }",                                                    // 27
            "",                                                         // 28
            "    boolean search(int key) {",                            // 29
            "        int index = key % 7;",                             // 30
            "        int steps = 0;",                                   // 31
            "        Node curr = table[index];",                        // 32
            "        while (curr != null) {",                           // 33
            "            steps++;",                                     // 34
            "            if (curr.key == key) {",                       // 35
            "                return true;",                             // 36
            "            }",                                             // 37
            "            curr = curr.next;",                            // 38
            "        }",                                                 // 39
            "        return false;",                                     // 40
            "    }",                                                     // 41
            "",                                                          // 42
            "    void printTable() {",                                   // 43
            "        for (int i = 0; i < 7; i++) {",                     // 44
            "            System.out.print(i + \": \");",                  // 45
            "            for (Node c = table[i]; c != null; c = c.next)", // 46
            "                System.out.print(c.key + \" -> \");",        // 47
            "            System.out.println(\"null\");",                  // 48
            "        }",                                                 // 49
            "    }",                                                     // 50
            "}"                                                          // 51
    );

    /** Nomor baris kode Hash Table di atas. */
    public static final class HashTableDemo {
        public static final int INIT = 11;

        public static final int INSERT_HASH = 15;
        public static final int INSERT_NODE = 16;
        public static final int INSERT_IF = 17;
        public static final int INSERT_PUT = 18;
        public static final int INSERT_COLLISION = 20;
        public static final int INSERT_TRAVERSE = 22;
        public static final int INSERT_MOVE = 23;
        public static final int INSERT_LINK = 25;

        public static final int SEARCH_HASH = 30;
        public static final int SEARCH_STEPS = 31;
        public static final int SEARCH_CURR = 32;
        public static final int SEARCH_WHILE = 33;
        public static final int SEARCH_STEPS_INC = 34;
        public static final int SEARCH_CHECK = 35;
        public static final int SEARCH_FOUND = 36;
        public static final int SEARCH_MOVE = 38;
        public static final int SEARCH_FAIL = 40;

        public static final int PRINT_TABLE = 44;

        private HashTableDemo() {
        }
    }

    /** 38 baris. Kode Menu 4 (Binary Search Tree). */
    public static final String BINARY_SEARCH_TREE = String.join("\n",
            "class BinarySearchTree {",                                               // 1
            "    Node root = null;",                                                   // 2
            "",                                                                         // 3
            "    void insert(int value) {",                                            // 4
            "        Node newNode = new Node(value);",                                 // 5
            "        if (root == null) {",                                             // 6
            "            root = newNode;",                                             // 7
            "            return;",                                                     // 8
            "        }",                                                               // 9
            "        Node curr = root;",                                               // 10
            "        while (true) {",                                                  // 11
            "            if (value < curr.value) {",                                   // 12
            "                if (curr.left == null) {",                                // 13
            "                    curr.left = newNode;",                                // 14
            "                    return;",                                             // 15
            "                }",                                                       // 16
            "                curr = curr.left;",                                       // 17
            "            } else if (value > curr.value) {",                            // 18
            "                if (curr.right == null) {",                               // 19
            "                    curr.right = newNode;",                               // 20
            "                    return;",                                             // 21
            "                }",                                                       // 22
            "                curr = curr.right;",                                      // 23
            "            } else {",                                                    // 24
            "                return; // duplikat diabaikan",                           // 25
            "            }",                                                           // 26
            "        }",                                                               // 27
            "    }",                                                                   // 28
            "",                                                                         // 29
            "    boolean search(int target) {",                                        // 30
            "        Node curr = root;",                                               // 31
            "        while (curr != null) {",                                          // 32
            "            if (target == curr.value) return true;",                      // 33
            "            curr = target < curr.value ? curr.left : curr.right;",        // 34
            "        }",                                                               // 35
            "        return false;",                                                   // 36
            "    }",                                                                   // 37
            "}"                                                                        // 38
    );

    /** Nomor baris kode Binary Search Tree di atas. */
    public static final class BstDemo {
        public static final int INIT = 2;

        public static final int INSERT_NEW = 5;
        public static final int INSERT_ROOT = 6;
        public static final int INSERT_ROOT_SET = 7;
        public static final int INSERT_CURR = 10;
        public static final int INSERT_LEFT_CMP = 12;
        public static final int INSERT_LEFT_EMPTY = 13;
        public static final int INSERT_LEFT_LINK = 14;
        public static final int INSERT_ADV_LEFT = 17;
        public static final int INSERT_RIGHT_CMP = 18;
        public static final int INSERT_RIGHT_EMPTY = 19;
        public static final int INSERT_RIGHT_LINK = 20;
        public static final int INSERT_ADV_RIGHT = 23;
        public static final int INSERT_DUP = 24;

        public static final int SEARCH_CURR = 31;
        public static final int SEARCH_WHILE = 32;
        public static final int SEARCH_FOUND = 33;
        public static final int SEARCH_MOVE = 34;
        public static final int SEARCH_FAIL = 36;

        public static final int DONE = 38;

        private BstDemo() {
        }
    }

    /** Nomor baris kode Insertion Sort di atas. */
    public static final class InsertionSort {
        public static final int N_INIT = 2;
        public static final int FOR_I = 3;
        public static final int KEY = 4;
        public static final int J_INIT = 5;
        public static final int WHILE = 7;
        public static final int SHIFT = 8;
        public static final int J_DEC = 10;
        public static final int PLACE = 12;
        public static final int DONE = 14;

        private InsertionSort() {
        }
    }
}
