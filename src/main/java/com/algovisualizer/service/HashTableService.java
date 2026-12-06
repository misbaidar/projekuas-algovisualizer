package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu 5 - Hash Table dengan separate chaining. Ukuran tabel tetap 7, hash
 * h = key % 7, dan setiap bucket menyimpan rantai (linked list) node berisi
 * pasangan key -> value. Key yang hash-nya sama tetap berada di bucket yang
 * sama; pencarian menelusuri rantai berdasarkan key.
 *
 * Value tiap entri diberi label A, B, C, ... sesuai urutan input karena form
 * hanya menerima angka (mewakili data yang disimpan bersama key).
 *
 * Operasi:
 *   INSERT : seluruh key disisipkan satu per satu.
 *   SEARCH : seluruh key disisipkan diam-diam, lalu key TERAKHIR dicari sebagai
 *            target sehingga penelusuran rantai bisa diamati.
 *
 * state  : { operation, size, buckets:[{index, chain:[{id, key, value}]}], key,
 *            hash, index, steps, collisions, occupied, nodes, target, found }
 */
@Service
public class HashTableService {

    public static final List<Integer> PRESET = List.of(15, 22, 8, 19, 29);
    public static final int TABLE_SIZE = 7;
    public static final int MAX_ITEMS = 6;
    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 99;

    public SimulationResponse simulate(String mode, List<?> rawData, String operation) {
        String op = normalizeOperation(operation);
        List<Integer> input = resolveInput(mode, rawData);

        SnapshotRecorder rec = new SnapshotRecorder();
        Table table = new Table();

        if ("SEARCH".equals(op)) {
            for (Integer key : input) {
                insertSilent(table, key);
            }
            search(rec, table, input.get(input.size() - 1));
        } else {
            rec.record(CodeLibrary.HashTableDemo.INIT,
                    "Inisialisasi hash table: " + TABLE_SIZE + " bucket kosong (indeks 0–"
                            + (TABLE_SIZE - 1) + "). Setiap bucket menampung rantai (linked list) berisi "
                            + "pasangan key → value, jadi key dengan hash sama tetap satu bucket.",
                    state(table, "INSERT", null, null, null, 0, null),
                    ptr("action", "INIT"), List.of());

            for (Integer key : input) {
                insert(rec, table, key);
            }

            rec.record(CodeLibrary.HashTableDemo.PRINT_TABLE,
                    summary(table, input.size()),
                    state(table, "INSERT", null, null, null, 0, null),
                    ptr("action", "DONE"), List.of());
        }

        SimulationResponse response = new SimulationResponse();
        response.setMenu("hash-table");
        response.setSourceCode(CodeLibrary.HASH_TABLE);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Hash Table (Separate Chaining)");
        meta.put("mode", normalizeMode(mode));
        meta.put("operation", op);
        meta.put("input", new ArrayList<>(input));
        meta.put("preset", PRESET);
        meta.put("tableSize", TABLE_SIZE);
        meta.put("maxItems", MAX_ITEMS);
        meta.put("minValue", MIN_VALUE);
        meta.put("maxValue", MAX_VALUE);
        meta.put("collisions", table.collisions);
        meta.put("bucketsUsed", table.occupied());
        meta.put("keys", table.keys());
        if ("SEARCH".equals(op)) {
            meta.put("target", input.get(input.size() - 1));
        }
        response.setMeta(meta);

        return response;
    }

    // ----------------------------------------------------------- insert

    private void insertSilent(Table table, int key) {
        int index = key % TABLE_SIZE;
        if (!table.buckets.get(index).isEmpty()) {
            table.collisions++;
        }
        table.buckets.get(index).add(new Node(table.nextId++, key, table.nextValue()));
    }

    private void insert(SnapshotRecorder rec, Table table, int key) {
        int index = key % TABLE_SIZE;
        Node node = new Node(table.nextId++, key, table.nextValue());

        rec.record(CodeLibrary.HashTableDemo.INSERT_HASH,
                "insert(" + key + "): index = " + key + " % " + TABLE_SIZE + " = " + index
                        + " → bucket tujuan.",
                state(table, "INSERT", key, index, index, 0, null),
                ptr("key", key, "hash", index, "index", index, "action", "HASH"), List.of());

        rec.record(CodeLibrary.HashTableDemo.INSERT_NODE,
                "Node baru(key = " + key + ", value = \"" + node.value
                        + "\") dibuat untuk disambungkan ke rantai bucket " + index + ".",
                state(table, "INSERT", key, index, index, 0, null),
                ptr("key", key, "hash", index, "index", index, "action", "HASH", "node", node.id),
                List.of(node.id));

        List<Node> chain = table.buckets.get(index);

        if (chain.isEmpty()) {
            rec.record(CodeLibrary.HashTableDemo.INSERT_IF,
                    "table[" + index + "] == null → bucket masih kosong, entri " + entryText(node)
                            + " langsung menjadi kepala rantai.",
                    state(table, "INSERT", key, index, index, 0, null),
                    ptr("key", key, "hash", index, "index", index, "action", "CHECK", "node", node.id),
                    List.of());

            chain.add(node);
            rec.record(CodeLibrary.HashTableDemo.INSERT_PUT,
                    "table[" + index + "] = node → rantai bucket " + index + ": " + chainText(chain) + ".",
                    state(table, "INSERT", key, index, index, 0, null),
                    ptr("key", key, "hash", index, "index", index, "action", "PLACE"),
                    List.of(node.id));
            return;
        }

        rec.record(CodeLibrary.HashTableDemo.INSERT_IF,
                "table[" + index + "] != null dan bucket " + index + " sudah berisi ["
                        + keysText(chain) + "] → COLLISION, tetapi entri " + entryText(node)
                        + " TETAP disimpan di bucket " + index + " sebagai node baru pada rantai.",
                state(table, "INSERT", key, index, index, 0, null),
                ptr("key", key, "hash", index, "index", index, "action", "COLLISION", "node", node.id),
                List.of(index));

        table.collisions++;
        rec.record(CodeLibrary.HashTableDemo.INSERT_COLLISION,
                "collisions++ → total " + table.collisions
                        + " collision. Rantai bucket " + index + " bertambah panjang, indeks tidak berpindah.",
                state(table, "INSERT", key, index, index, 0, null),
                ptr("key", key, "hash", index, "index", index, "action", "COLLISION", "node", node.id),
                List.of(index));

        for (int j = 0; j < chain.size(); j++) {
            Node curr = chain.get(j);
            boolean hasNext = j + 1 < chain.size();

            rec.record(CodeLibrary.HashTableDemo.INSERT_TRAVERSE,
                    hasNext
                            ? "curr.next != null → lanjut menelusuri rantai dari node " + entryText(curr) + "."
                            : "curr.next == null → node " + entryText(curr) + " adalah ujung rantai.",
                    state(table, "INSERT", key, index, index, 0, null),
                    ptr("key", key, "hash", index, "index", index, "action", "CHECK", "curr", curr.id),
                    List.of(curr.id));

            if (hasNext) {
                Node next = chain.get(j + 1);
                rec.record(CodeLibrary.HashTableDemo.INSERT_MOVE,
                        "curr = curr.next → sekarang di node " + entryText(next) + ".",
                        state(table, "INSERT", key, index, index, 0, null),
                        ptr("key", key, "hash", index, "index", index, "action", "CHECK", "curr", next.id),
                        List.of(next.id));
            }
        }

        chain.add(node);
        rec.record(CodeLibrary.HashTableDemo.INSERT_LINK,
                "curr.next = node → entri " + entryText(node) + " disambungkan di ekor rantai bucket "
                        + index + ": " + chainText(chain) + ".",
                state(table, "INSERT", key, index, index, 0, null),
                ptr("key", key, "hash", index, "index", index, "action", "PLACE"),
                List.of(node.id));
    }

    // ----------------------------------------------------------- search

    private void search(SnapshotRecorder rec, Table table, int target) {
        int index = target % TABLE_SIZE;
        List<Node> chain = table.buckets.get(index);

        rec.record(CodeLibrary.HashTableDemo.SEARCH_HASH,
                "search(" + target + "): index = " + target + " % " + TABLE_SIZE + " = " + index
                        + " → hanya bucket " + index + " yang perlu diperiksa.",
                state(table, "SEARCH", target, index, index, 0, null),
                ptr("key", target, "hash", index, "index", index, "steps", 0, "action", "SEARCH"),
                List.of());

        rec.record(CodeLibrary.HashTableDemo.SEARCH_STEPS,
                "steps = 0 → belum ada node rantai yang dibandingkan.",
                state(table, "SEARCH", target, index, index, 0, null),
                ptr("key", target, "hash", index, "index", index, "steps", 0, "action", "SEARCH"),
                List.of());

        if (chain.isEmpty()) {
            rec.record(CodeLibrary.HashTableDemo.SEARCH_FAIL,
                    "table[" + index + "] == null → rantai kosong, key " + target
                            + " TIDAK ditemukan. return false.",
                    state(table, "SEARCH", target, index, index, 0, Boolean.FALSE),
                    ptr("key", target, "hash", index, "index", index, "steps", 0, "action", "NOTFOUND"),
                    List.of());
            return;
        }

        rec.record(CodeLibrary.HashTableDemo.SEARCH_CURR,
                "curr = table[" + index + "] → mulai dari kepala rantai (node "
                        + entryText(chain.get(0)) + ").",
                state(table, "SEARCH", target, index, index, 0, null),
                ptr("key", target, "hash", index, "index", index, "steps", 0,
                        "action", "CHECK", "curr", chain.get(0).id),
                List.of(chain.get(0).id));

        int steps = 0;
        for (int j = 0; j < chain.size(); j++) {
            Node curr = chain.get(j);

            rec.record(CodeLibrary.HashTableDemo.SEARCH_WHILE,
                    "curr != null → periksa node " + entryText(curr) + " pada rantai bucket " + index + ".",
                    state(table, "SEARCH", target, index, index, steps, null),
                    ptr("key", target, "hash", index, "index", index, "steps", steps,
                            "action", "CHECK", "curr", curr.id),
                    List.of(curr.id));

            steps++;
            rec.record(CodeLibrary.HashTableDemo.SEARCH_STEPS_INC,
                    "steps++ → " + steps + " node sudah dibandingkan.",
                    state(table, "SEARCH", target, index, index, steps, null),
                    ptr("key", target, "hash", index, "index", index, "steps", steps,
                            "action", "CHECK", "curr", curr.id),
                    List.of(curr.id));

            if (curr.key == target) {
                rec.record(CodeLibrary.HashTableDemo.SEARCH_CHECK,
                        "curr.key == " + target + " → cocok dengan target.",
                        state(table, "SEARCH", target, index, index, steps, null),
                        ptr("key", target, "hash", index, "index", index, "steps", steps,
                                "action", "FOUND", "curr", curr.id),
                        List.of(curr.id));

                rec.record(CodeLibrary.HashTableDemo.SEARCH_FOUND,
                        "return true → key " + target + " ditemukan di bucket " + index + " pada node ke-"
                                + steps + " dengan value \"" + curr.value + "\" (rantai " + chainText(chain) + ").",
                        state(table, "SEARCH", target, index, index, steps, Boolean.TRUE),
                        ptr("key", target, "hash", index, "index", index, "steps", steps,
                                "action", "FOUND", "curr", curr.id),
                        List.of(curr.id));
                return;
            }

            rec.record(CodeLibrary.HashTableDemo.SEARCH_CHECK,
                    "curr.key = " + curr.key + " (value \"" + curr.value + "\") ≠ " + target
                            + " → bukan target, lanjut ke node berikutnya.",
                    state(table, "SEARCH", target, index, index, steps, null),
                    ptr("key", target, "hash", index, "index", index, "steps", steps,
                            "action", "CHECK", "curr", curr.id),
                    List.of(curr.id));

            if (j + 1 < chain.size()) {
                Node next = chain.get(j + 1);
                rec.record(CodeLibrary.HashTableDemo.SEARCH_MOVE,
                        "curr = curr.next → pindah ke node " + entryText(next) + ".",
                        state(table, "SEARCH", target, index, index, steps, null),
                        ptr("key", target, "hash", index, "index", index, "steps", steps,
                                "action", "CHECK", "curr", next.id),
                        List.of(next.id));
            }
        }

        rec.record(CodeLibrary.HashTableDemo.SEARCH_FAIL,
                "curr == null → rantai bucket " + index + " habis, key " + target
                        + " TIDAK ditemukan. return false.",
                state(table, "SEARCH", target, index, index, steps, Boolean.FALSE),
                ptr("key", target, "hash", index, "index", index, "steps", steps, "action", "NOTFOUND"),
                List.of());
    }

    // ---------------------------------------------------------------- input

    private String normalizeOperation(String operation) {
        if (operation == null || operation.isBlank()) {
            return "INSERT";
        }
        String upper = operation.trim().toUpperCase();
        if (!upper.equals("INSERT") && !upper.equals("SEARCH")) {
            throw new IllegalArgumentException("Operasi tidak dikenal: " + operation
                    + ". Gunakan INSERT atau SEARCH.");
        }
        return upper;
    }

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

    private List<Integer> resolveInput(String mode, List<?> rawData) {
        if ("PRESET".equals(normalizeMode(mode))) {
            return new ArrayList<>(PRESET);
        }
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException("Input manual masih kosong. Masukkan 1–" + MAX_ITEMS
                    + " angka (" + MIN_VALUE + "–" + MAX_VALUE + ").");
        }
        if (rawData.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Maksimal " + MAX_ITEMS + " angka, kamu memasukkan "
                    + rawData.size() + " angka.");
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

    private String summary(Table table, int count) {
        StringBuilder chain = new StringBuilder();
        for (int i = 0; i < TABLE_SIZE; i++) {
            if (i > 0) {
                chain.append(" · ");
            }
            chain.append(i).append(": ").append(chainText(table.buckets.get(i)));
        }

        return "Selesai! " + table.keys() + " entri key → value menempati " + table.occupied() + " dari "
                + TABLE_SIZE + " bucket setelah " + count + " key, dengan " + table.collisions
                + " collision. Tabel [" + chain + "].";
    }

    private String entryText(Node node) {
        return node.key + ":" + node.value;
    }

    private String chainText(List<Node> chain) {
        if (chain.isEmpty()) {
            return "null";
        }
        StringBuilder text = new StringBuilder();
        for (Node node : chain) {
            text.append(entryText(node)).append(" → ");
        }
        return text.append("null").toString();
    }

    private String keysText(List<Node> chain) {
        StringBuilder text = new StringBuilder();
        for (Node node : chain) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(node.key).append(":").append(node.value);
        }
        return text.toString();
    }

    private Map<String, Object> state(Table table, String operation, Integer key, Integer hash,
                                      Integer index, int steps, Boolean found) {
        List<Object> buckets = new ArrayList<>();
        for (int i = 0; i < TABLE_SIZE; i++) {
            List<Object> chain = new ArrayList<>();
            for (Node node : table.buckets.get(i)) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", node.id);
                item.put("key", node.key);
                item.put("value", node.value);
                chain.add(item);
            }
            Map<String, Object> bucket = new LinkedHashMap<>();
            bucket.put("index", i);
            bucket.put("chain", chain);
            buckets.add(bucket);
        }

        Map<String, Object> state = new LinkedHashMap<>();
        state.put("operation", operation);
        state.put("size", TABLE_SIZE);
        state.put("buckets", buckets);
        state.put("key", key);
        state.put("hash", hash);
        state.put("index", index);
        state.put("steps", steps);
        state.put("collisions", table.collisions);
        state.put("occupied", table.occupied());
        state.put("nodes", table.keys());
        state.put("target", "SEARCH".equals(operation) ? key : null);
        state.put("found", found);
        return state;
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
        final int key;
        final String value;

        Node(int id, int key, String value) {
            this.id = id;
            this.key = key;
            this.value = value;
        }
    }

    private static final class Table {
        final List<List<Node>> buckets = new ArrayList<>();
        int collisions;
        int nextId = 1;
        int nextLabel = 0;

        Table() {
            for (int i = 0; i < TABLE_SIZE; i++) {
                buckets.add(new ArrayList<>());
            }
        }

        String nextValue() {
            return String.valueOf((char) ('A' + nextLabel++));
        }

        int occupied() {
            int total = 0;
            for (List<Node> bucket : buckets) {
                if (!bucket.isEmpty()) {
                    total++;
                }
            }
            return total;
        }

        int keys() {
            int total = 0;
            for (List<Node> bucket : buckets) {
                total += bucket.size();
            }
            return total;
        }
    }
}
