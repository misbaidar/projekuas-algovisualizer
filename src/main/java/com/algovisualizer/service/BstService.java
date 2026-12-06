package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu 4 - Binary Search Tree. Nilai lebih kecil masuk ke anak kiri, nilai lebih
 * besar ke anak kanan, duplikat diabaikan. Setiap perbandingan dan perpindahan
 * curr direkam, termasuk jalur (path) yang sudah dilalui.
 *
 * state  : { nodes: [{id, value, left, right, depth, order}], root, size, height, pending }
 * pointer: key (nilai baru/target), curr, path, root, found
 */
@Service
public class BstService {

    public static final List<Integer> PRESET = List.of(50, 30, 70, 20, 40, 60, 80);
    public static final int MAX_NODES = 9;
    public static final int MIN_VALUE = 1;
    public static final int MAX_VALUE = 99;

    public static final String OP_INSERT = "INSERT";
    public static final String OP_SEARCH = "SEARCH";
    public static final List<String> OPERATIONS = List.of(OP_INSERT, OP_SEARCH);

    public SimulationResponse simulate(String mode, List<?> rawData, String operation) {
        List<Integer> input = resolveInput(mode, rawData);
        String op = normalizeOperation(operation);

        SnapshotRecorder rec = new SnapshotRecorder();
        Ctx ctx = new Ctx(rec);

        if (OP_SEARCH.equals(op)) {
            for (Integer value : input) {
                insertSilent(ctx, value);
            }
            int target = input.get(input.size() - 1);
            ctx.target = target;

            rec.record(CodeLibrary.BstDemo.INIT,
                    "Tree siap dibangun dari " + input.size() + " nilai. Sekarang search(" + target
                            + "): mulai dari root, bandingkan target dengan nilai tiap node.",
                    state(ctx),
                    ptr("key", target, "root", ctx.root == null ? null : ctx.root.id, "action", "INIT"),
                    List.of());

            search(ctx, target);
        } else {
            rec.record(CodeLibrary.BstDemo.INIT,
                    "Inisialisasi BST: root = null. " + input.size()
                            + " nilai akan di-insert satu per satu: ke kiri bila lebih kecil, ke kanan bila lebih besar.",
                    state(ctx), ptr("action", "INIT"), List.of());

            for (Integer value : input) {
                insert(ctx, value);
            }
        }

        List<Object> allIds = new ArrayList<>();
        collectIds(ctx.root, allIds);

        rec.record(CodeLibrary.BstDemo.DONE,
                summary(ctx, op),
                state(ctx),
                ptr("root", ctx.root == null ? null : ctx.root.id, "action", "DONE"),
                allIds);

        SimulationResponse response = new SimulationResponse();
        response.setMenu("bst");
        response.setSourceCode(CodeLibrary.BINARY_SEARCH_TREE);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Binary Search Tree");
        meta.put("operation", op);
        meta.put("mode", normalizeMode(mode));
        meta.put("input", new ArrayList<>(input));
        meta.put("preset", PRESET);
        meta.put("maxNodes", MAX_NODES);
        meta.put("minValue", MIN_VALUE);
        meta.put("maxValue", MAX_VALUE);
        if (OP_SEARCH.equals(op)) {
            meta.put("target", ctx.target);
            meta.put("found", ctx.found);
        }
        response.setMeta(meta);

        return response;
    }

    // ----------------------------------------------------------- insert

    private void insert(Ctx ctx, int value) {
        int newId = ctx.nextId;

        ctx.rec.record(CodeLibrary.BstDemo.INSERT_NEW,
                "insert(" + value + "): buat node baru #" + newId + " dengan nilai " + value + ".",
                state(ctx, value), ptr("key", value, "action", "NEW"), List.of());

        Node newNode = new Node(ctx.nextId++, value);

        if (ctx.root == null) {
            ctx.rec.record(CodeLibrary.BstDemo.INSERT_ROOT,
                    "root == null → BST masih kosong, node baru langsung menjadi akar.",
                    state(ctx, value), ptr("key", value, "action", "CHECK"), List.of());

            ctx.root = newNode;
            ctx.rec.record(CodeLibrary.BstDemo.INSERT_ROOT_SET,
                    "root = newNode → " + value + " sekarang menjadi akar BST.",
                    state(ctx), ptr("root", newNode.id, "key", value, "action", "LINK"),
                    List.of(newNode.id));
            return;
        }

        List<Object> path = new ArrayList<>();
        Node curr = ctx.root;
        path.add(curr.id);

        ctx.rec.record(CodeLibrary.BstDemo.INSERT_CURR,
                "curr = root → node #" + curr.id + " (nilai " + curr.data
                        + "). Telusuri dari akar untuk mencari posisi " + value + ".",
                state(ctx, value),
                ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "TRAVERSE"),
                List.of(curr.id));

        while (true) {
            if (value < curr.data) {
                ctx.rec.record(CodeLibrary.BstDemo.INSERT_LEFT_CMP,
                        value + " < " + curr.data + " → nilainya lebih kecil, ambil jalur anak KIRI node #"
                                + curr.id + ".",
                        state(ctx, value),
                        ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "LEFT"),
                        List.of(curr.id));

                if (curr.left == null) {
                    ctx.rec.record(CodeLibrary.BstDemo.INSERT_LEFT_EMPTY,
                            "curr.left == null → slot anak kiri node #" + curr.id + " masih kosong.",
                            state(ctx, value),
                            ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "LEFT"),
                            List.of(curr.id));

                    curr.left = newNode;
                    path.add(newNode.id);
                    ctx.rec.record(CodeLibrary.BstDemo.INSERT_LEFT_LINK,
                            "curr.left = newNode → nilai " + value
                                    + " tersambung sebagai anak kiri node " + curr.data + ".",
                            state(ctx),
                            ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "LINK"),
                            List.of(newNode.id));
                    return;
                }

                curr = curr.left;
                path.add(curr.id);
                ctx.rec.record(CodeLibrary.BstDemo.INSERT_ADV_LEFT,
                        "curr = curr.left → curr sekarang node #" + curr.id + " (nilai " + curr.data + ").",
                        state(ctx, value),
                        ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "TRAVERSE"),
                        List.of(curr.id));
            } else if (value > curr.data) {
                ctx.rec.record(CodeLibrary.BstDemo.INSERT_RIGHT_CMP,
                        value + " > " + curr.data + " → nilainya lebih besar, ambil jalur anak KANAN node #"
                                + curr.id + ".",
                        state(ctx, value),
                        ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "RIGHT"),
                        List.of(curr.id));

                if (curr.right == null) {
                    ctx.rec.record(CodeLibrary.BstDemo.INSERT_RIGHT_EMPTY,
                            "curr.right == null → slot anak kanan node #" + curr.id + " masih kosong.",
                            state(ctx, value),
                            ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "RIGHT"),
                            List.of(curr.id));

                    curr.right = newNode;
                    path.add(newNode.id);
                    ctx.rec.record(CodeLibrary.BstDemo.INSERT_RIGHT_LINK,
                            "curr.right = newNode → nilai " + value
                                    + " tersambung sebagai anak kanan node " + curr.data + ".",
                            state(ctx),
                            ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "LINK"),
                            List.of(newNode.id));
                    return;
                }

                curr = curr.right;
                path.add(curr.id);
                ctx.rec.record(CodeLibrary.BstDemo.INSERT_ADV_RIGHT,
                        "curr = curr.right → curr sekarang node #" + curr.id + " (nilai " + curr.data + ").",
                        state(ctx, value),
                        ptr("key", value, "curr", curr.id, "path", new ArrayList<>(path), "action", "TRAVERSE"),
                        List.of(curr.id));
            } else {
                ctx.rec.record(CodeLibrary.BstDemo.INSERT_DUP,
                        value + " == " + curr.data
                                + " → nilai sudah ada di BST, duplikat diabaikan (BST tanpa duplikat).",
                        state(ctx, value),
                        ptr("key", value, "curr", curr.id, "action", "DUP"),
                        List.of(curr.id));
                return;
            }
        }
    }

    // ----------------------------------------------------------- search

    private void search(Ctx ctx, int target) {
        if (ctx.root == null) {
            ctx.rec.record(CodeLibrary.BstDemo.SEARCH_FAIL,
                    "curr = root = null → tree kosong, nilai " + target + " tidak ditemukan.",
                    state(ctx), ptr("key", target, "action", "NOTFOUND"), List.of());
            return;
        }

        List<Object> path = new ArrayList<>();
        Node curr = ctx.root;
        path.add(curr.id);

        ctx.rec.record(CodeLibrary.BstDemo.SEARCH_CURR,
                "curr = root → node #" + curr.id + " (nilai " + curr.data
                        + "). Pencarian " + target + " dimulai dari akar.",
                state(ctx),
                ptr("key", target, "curr", curr.id, "path", new ArrayList<>(path), "action", "TRAVERSE"),
                List.of(curr.id));

        while (curr != null) {
            ctx.comparisons++;

            ctx.rec.record(CodeLibrary.BstDemo.SEARCH_WHILE,
                    "curr != null → periksa node #" + curr.id + " (nilai " + curr.data + ").",
                    state(ctx),
                    ptr("key", target, "curr", curr.id, "path", new ArrayList<>(path), "action", "TRAVERSE"),
                    List.of(curr.id));

            if (target == curr.data) {
                ctx.found = true;
                ctx.rec.record(CodeLibrary.BstDemo.SEARCH_FOUND,
                        "target == curr.value (" + target + " == " + curr.data + ") → DITEMUKAN di node #"
                                + curr.id + " setelah " + ctx.comparisons + " perbandingan.",
                        state(ctx),
                        ptr("key", target, "curr", curr.id, "found", curr.id,
                                "path", new ArrayList<>(path), "action", "FOUND"),
                        List.of(curr.id));
                return;
            }

            boolean goLeft = target < curr.data;
            Node next = goLeft ? curr.left : curr.right;
            String symbol = goLeft ? "<" : ">";
            String direction = goLeft ? "KIRI" : "KANAN";
            String nextInfo = next == null
                    ? "null (tidak ada anak " + (goLeft ? "kiri" : "kanan") + ")"
                    : "node #" + next.id + " (nilai " + next.data + ")";

            ctx.rec.record(CodeLibrary.BstDemo.SEARCH_MOVE,
                    target + " " + symbol + " " + curr.data + " → ambil jalur " + direction
                            + ": curr = curr." + (goLeft ? "left" : "right") + " → " + nextInfo + ".",
                    state(ctx),
                    ptr("key", target, "curr", curr.id, "path", new ArrayList<>(path),
                            "action", goLeft ? "LEFT" : "RIGHT"),
                    List.of(curr.id));

            curr = next;
            if (curr != null) {
                path.add(curr.id);
            }
        }

        ctx.rec.record(CodeLibrary.BstDemo.SEARCH_FAIL,
                "curr == null → jalur berakhir tanpa kecocokan. Nilai " + target + " TIDAK ditemukan ("
                        + ctx.comparisons + " perbandingan).",
                state(ctx), ptr("key", target, "action", "NOTFOUND"), List.of());
    }

    /** Insert tanpa merekam snapshot: dipakai untuk menyiapkan tree pada mode SEARCH. */
    private void insertSilent(Ctx ctx, int value) {
        Node newNode = new Node(ctx.nextId++, value);

        if (ctx.root == null) {
            ctx.root = newNode;
            return;
        }

        Node curr = ctx.root;
        while (true) {
            if (value < curr.data) {
                if (curr.left == null) {
                    curr.left = newNode;
                    return;
                }
                curr = curr.left;
            } else if (value > curr.data) {
                if (curr.right == null) {
                    curr.right = newNode;
                    return;
                }
                curr = curr.right;
            } else {
                return;
            }
        }
    }

    // ---------------------------------------------------------------- input

    private String normalizeMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return "PRESET";
        }
        String upper = mode.trim().toUpperCase();
        if (!upper.equals("PRESET") && !upper.equals("MANUAL")) {
            throw new IllegalArgumentException("Mode tidak dikenal: " + mode + ". Gunakan PRESET atau MANUAL.");
        }
        return upper;
    }

    private String normalizeOperation(String operation) {
        if (operation == null || operation.isBlank()) {
            return OP_INSERT;
        }
        String upper = operation.trim().toUpperCase();
        if (!OPERATIONS.contains(upper)) {
            throw new IllegalArgumentException("Operasi tidak dikenal: " + operation
                    + ". Gunakan INSERT atau SEARCH.");
        }
        return upper;
    }

    private List<Integer> resolveInput(String mode, List<?> rawData) {
        if ("PRESET".equals(normalizeMode(mode))) {
            return new ArrayList<>(PRESET);
        }
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException("Input manual masih kosong. Masukkan 1–" + MAX_NODES
                    + " node (angka 1–99).");
        }
        if (rawData.size() > MAX_NODES) {
            throw new IllegalArgumentException("Maksimal " + MAX_NODES + " node, kamu memasukkan "
                    + rawData.size() + " node.");
        }

        List<Integer> values = new ArrayList<>();
        for (Object raw : rawData) {
            Integer value = toInt(raw);
            if (value == null) {
                throw new IllegalArgumentException("Nilai '" + raw + "' bukan angka bulat. Gunakan angka "
                        + MIN_VALUE + "–" + MAX_VALUE + ".");
            }
            if (value < MIN_VALUE || value > MAX_VALUE) {
                throw new IllegalArgumentException("Nilai " + value + " di luar batas "
                        + MIN_VALUE + "–" + MAX_VALUE + ".");
            }
            values.add(value);
        }
        return values;
    }

    private Integer toInt(Object raw) {
        if (raw instanceof Number number) {
            double d = number.doubleValue();
            if (d != Math.floor(d) || Double.isInfinite(d)) {
                return null;
            }
            return (int) d;
        }
        if (raw instanceof String text) {
            String trimmed = text.trim();
            if (trimmed.matches("-?\\d{1,3}")) {
                return Integer.parseInt(trimmed);
            }
        }
        return null;
    }

    // --------------------------------------------------------------- helper

    private String summary(Ctx ctx, String op) {
        List<Integer> inOrder = new ArrayList<>();
        inOrder(ctx.root, inOrder);

        if (inOrder.isEmpty()) {
            return "Selesai! BST masih kosong (root == null).";
        }

        StringBuilder chain = new StringBuilder();
        for (Integer value : inOrder) {
            if (chain.length() > 0) {
                chain.append(" → ");
            }
            chain.append(value);
        }

        if (OP_SEARCH.equals(op)) {
            return "Pencarian selesai: nilai " + ctx.target
                    + (ctx.found ? " DITEMUKAN" : " TIDAK ditemukan")
                    + " setelah " + ctx.comparisons + " perbandingan. In-order BST: " + chain + ".";
        }

        return "Selesai! BST berisi " + inOrder.size() + " node dengan tinggi " + height(ctx.root)
                + ". In-order: " + chain + " (selalu terurut menaik).";
    }

    private void inOrder(Node node, List<Integer> out) {
        if (node == null) {
            return;
        }
        inOrder(node.left, out);
        out.add(node.data);
        inOrder(node.right, out);
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    private void collectIds(Node node, List<Object> out) {
        if (node == null) {
            return;
        }
        out.add(node.id);
        collectIds(node.left, out);
        collectIds(node.right, out);
    }

    private Map<String, Object> state(Ctx ctx) {
        return state(ctx, null);
    }

    /**
     * state tree saat ini. order = indeks in-order (dipakai renderer sebagai posisi
     * horizontal) dan depth = level node, sehingga layout tidak tumpang tindih.
     * pending = nilai node baru yang belum tersambung (ditampilkan terpisah).
     */
    private Map<String, Object> state(Ctx ctx, Integer pending) {
        List<Object> nodes = new ArrayList<>();
        int[] order = {0};
        int[] maxDepth = {0};
        collect(ctx.root, 0, order, maxDepth, nodes);

        Map<String, Object> state = new LinkedHashMap<>();
        state.put("nodes", nodes);
        state.put("root", ctx.root == null ? null : ctx.root.id);
        state.put("size", nodes.size());
        state.put("height", ctx.root == null ? 0 : maxDepth[0] + 1);
        state.put("pending", pending);
        return state;
    }

    private void collect(Node node, int depth, int[] order, int[] maxDepth, List<Object> out) {
        if (node == null) {
            return;
        }

        collect(node.left, depth + 1, order, maxDepth, out);

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", node.id);
        item.put("value", node.data);
        item.put("left", node.left == null ? null : node.left.id);
        item.put("right", node.right == null ? null : node.right.id);
        item.put("depth", depth);
        item.put("order", order[0]++);
        out.add(item);
        maxDepth[0] = Math.max(maxDepth[0], depth);

        collect(node.right, depth + 1, order, maxDepth, out);
    }

    private Map<String, Object> ptr(Object... keyValues) {
        Map<String, Object> pointers = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            if (keyValues[i + 1] != null) {
                pointers.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
            }
        }
        return pointers;
    }

    // ---------------------------------------------------------------- model

    private static final class Node {
        final int id;
        final int data;
        Node left;
        Node right;

        Node(int id, int data) {
            this.id = id;
            this.data = data;
        }
    }

    private static final class Ctx {
        final SnapshotRecorder rec;
        Node root;
        int nextId = 1;
        int target;
        int comparisons;
        boolean found;

        Ctx(SnapshotRecorder rec) {
            this.rec = rec;
        }
    }
}
