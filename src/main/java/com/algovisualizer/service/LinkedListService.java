package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu 3 - Singly Linked List. List dibangun dari nilai input dengan operasi
 * insertLast, insertFirst, atau deleteLast. Setiap perpindahan curr direkam.
 */
@Service
public class LinkedListService {

    public static final List<Integer> PRESET = List.of(10, 25, 40, 55);
    public static final int MAX_NODES = 7;
    public static final int MIN_VALUE = 1;
    public static final int MAX_VALUE = 99;

    public static final String OP_APPEND = "APPEND";
    public static final String OP_PREPEND = "PREPEND";
    public static final String OP_DELETE = "DELETE";
    public static final List<String> OPERATIONS = List.of(OP_APPEND, OP_PREPEND, OP_DELETE);

    public SimulationResponse simulate(String mode, List<?> rawData, String operation) {
        List<Integer> input = resolveInput(mode, rawData);
        String op = normalizeOperation(operation);

        SnapshotRecorder rec = new SnapshotRecorder();
        Ctx ctx = new Ctx(rec);

        rec.record(CodeLibrary.LinkedListDemo.INIT,
                "Inisialisasi: head = null, list masih kosong. " + input.size()
                        + " node akan diproses dengan operasi " + label(op) + ".",
                state(ctx), ptr("action", "INIT"), List.of());

        if (OP_PREPEND.equals(op)) {
            for (Integer value : input) {
                prepend(ctx, value);
            }
        } else {
            for (Integer value : input) {
                append(ctx, value);
            }
            if (OP_DELETE.equals(op)) {
                deleteLast(ctx);
            }
        }

        List<Object> allIds = new ArrayList<>();
        for (Node node = ctx.head; node != null; node = node.next) {
            allIds.add(node.id);
        }
        rec.record(CodeLibrary.LinkedListDemo.DONE,
                summary(op, ctx),
                state(ctx),
                ptr("head", ctx.head == null ? null : ctx.head.id, "action", "DONE"),
                allIds);

        SimulationResponse response = new SimulationResponse();
        response.setMenu("linked-list");
        response.setSourceCode(CodeLibrary.LINKED_LIST);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Singly Linked List");
        meta.put("operation", op);
        meta.put("mode", normalizeMode(mode));
        meta.put("input", new ArrayList<>(input));
        meta.put("preset", PRESET);
        meta.put("maxNodes", MAX_NODES);
        meta.put("minValue", MIN_VALUE);
        meta.put("maxValue", MAX_VALUE);
        response.setMeta(meta);

        return response;
    }

    // ----------------------------------------------------------- operasi

    private void append(Ctx ctx, int value) {
        ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_NEW,
                "insertLast(" + value + "): buat node baru dengan data " + value + ".",
                state(ctx), ptr("newNode", value, "action", "CHECK"), List.of());

        Node newNode = new Node(ctx.nextId++, value);

        if (ctx.head == null) {
            ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_EMPTY,
                    "head == null → list masih kosong, node baru langsung menjadi head.",
                    state(ctx), ptr("newNode", value, "action", "CHECK"), List.of());

            ctx.head = newNode;
            ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_HEAD,
                    "head = newNode. Node " + value + " sekarang menjadi satu-satunya node.",
                    state(ctx), ptr("head", newNode.id, "action", "LINK"), List.of(newNode.id));
            return;
        }

        ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_CURR,
                "curr = head (node " + ctx.head.id + ", data " + ctx.head.data
                        + "). Telusuri list sampai menemukan ekor.",
                state(ctx), ptr("head", ctx.head.id, "curr", ctx.head.id, "action", "TRAVERSE"),
                List.of(ctx.head.id));

        Node curr = ctx.head;
        while (curr.next != null) {
            ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_WHILE,
                    "curr.next != null → node " + curr.data + " belum menjadi ekor, curr harus maju.",
                    state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                    List.of(curr.id));

            curr = curr.next;
            ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_ADVANCE,
                    "curr = curr.next → curr sekarang di node " + curr.id + " (data " + curr.data + ").",
                    state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                    List.of(curr.id));
        }

        ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_WHILE,
                "curr.next == null → node " + curr.data + " adalah ekor, loop berhenti.",
                state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                List.of(curr.id));

        curr.next = newNode;
        ctx.rec.record(CodeLibrary.LinkedListDemo.LAST_LINK,
                "curr.next = newNode → node " + value + " tersambung di akhir list.",
                state(ctx),
                ptr("head", ctx.head.id, "curr", curr.id, "newNode", value, "action", "LINK"),
                List.of(newNode.id));
    }

    private void prepend(Ctx ctx, int value) {
        ctx.rec.record(CodeLibrary.LinkedListDemo.FIRST_NEW,
                "insertFirst(" + value + "): buat node baru dengan data " + value + ".",
                state(ctx), ptr("newNode", value, "action", "CHECK"), List.of());

        Node newNode = new Node(ctx.nextId++, value);
        String nextInfo = ctx.head == null
                ? "null (list masih kosong)"
                : "node " + ctx.head.id + " (data " + ctx.head.data + ")";

        ctx.rec.record(CodeLibrary.LinkedListDemo.FIRST_LINK,
                "newNode.next = head → " + nextInfo + ".",
                state(ctx), ptr("newNode", value, "action", "CHECK"), List.of());

        newNode.next = ctx.head;
        ctx.head = newNode;
        ctx.rec.record(CodeLibrary.LinkedListDemo.FIRST_HEAD,
                "head = newNode. Node " + value + " kini berada di depan list.",
                state(ctx), ptr("head", newNode.id, "action", "LINK"), List.of(newNode.id));
    }

    private void deleteLast(Ctx ctx) {
        ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_EMPTY,
                "deleteLast(): cek head == null → "
                        + (ctx.head == null ? "true, list kosong." : "false, list berisi node."),
                state(ctx), ptr("action", "CHECK"), List.of());

        if (ctx.head == null) {
            return;
        }

        boolean onlyOne = ctx.head.next == null;
        ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_ONLY,
                "Cek head.next == null → " + (onlyOne
                        ? "true, list hanya punya satu node (head)."
                        : "false, masih ada node setelah head."),
                state(ctx), ptr("head", ctx.head.id, "action", "CHECK"), List.of(ctx.head.id));

        if (onlyOne) {
            int removed = ctx.head.data;
            ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_HEAD_NULL,
                    "head.next == null → satu-satunya node (" + removed + ") dihapus: head = null.",
                    state(ctx), ptr("head", ctx.head.id, "action", "DELETE"), List.of(ctx.head.id));
            ctx.head = null;
            return;
        }

        Node curr = ctx.head;
        ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_CURR,
                "curr = head (node " + curr.id + ", data " + curr.data
                        + "). Cari node tepat sebelum ekor.",
                state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                List.of(curr.id));

        while (curr.next.next != null) {
            ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_WHILE,
                    "curr.next.next != null → node " + curr.next.data
                            + " masih punya penerus, curr maju.",
                    state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                    List.of(curr.id));

            curr = curr.next;
            ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_ADVANCE,
                    "curr = curr.next → curr sekarang node " + curr.id + " (data " + curr.data + ").",
                    state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                    List.of(curr.id));
        }

        ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_WHILE,
                "curr.next.next == null → node " + curr.data
                        + " adalah node sebelum ekor, loop berhenti.",
                state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "TRAVERSE"),
                List.of(curr.id));

        int removed = curr.next.data;
        ctx.rec.record(CodeLibrary.LinkedListDemo.DEL_UNLINK,
                "curr.next = null → node ekor (" + removed + ") dilepas dari list.",
                state(ctx), ptr("head", ctx.head.id, "curr", curr.id, "action", "DELETE"),
                List.of(curr.next.id));
        curr.next = null;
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
            return OP_APPEND;
        }
        String upper = operation.trim().toUpperCase();
        if (!OPERATIONS.contains(upper)) {
            throw new IllegalArgumentException("Operasi tidak dikenal: " + operation
                    + ". Gunakan APPEND, PREPEND, atau DELETE.");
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

    private String label(String op) {
        return switch (op) {
            case OP_PREPEND -> "insertFirst";
            case OP_DELETE -> "insertLast + deleteLast";
            default -> "insertLast";
        };
    }

    private String summary(String op, Ctx ctx) {
        List<Integer> data = new ArrayList<>();
        for (Node node = ctx.head; node != null; node = node.next) {
            data.add(node.data);
        }

        if (data.isEmpty()) {
            return "Selesai! Operasi " + label(op) + " selesai, list sekarang kosong (head == null).";
        }

        StringBuilder chain = new StringBuilder();
        for (Integer value : data) {
            chain.append(value).append(" → ");
        }
        chain.append("null");

        return "Selesai! Operasi " + label(op) + " selesai. List: " + chain
                + " (" + data.size() + " node, head = " + data.get(0) + ").";
    }

    private Map<String, Object> state(Ctx ctx) {
        List<Object> nodes = new ArrayList<>();
        int index = 0;
        for (Node node = ctx.head; node != null; node = node.next) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", node.id);
            item.put("data", node.data);
            item.put("nextId", node.next == null ? null : node.next.id);
            item.put("index", index++);
            nodes.add(item);
        }

        Map<String, Object> state = new LinkedHashMap<>();
        state.put("nodes", nodes);
        state.put("head", ctx.head == null ? null : ctx.head.id);
        state.put("size", nodes.size());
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
        final int data;
        Node next;

        Node(int id, int data) {
            this.id = id;
            this.data = data;
        }
    }

    private static final class Ctx {
        final SnapshotRecorder rec;
        Node head;
        int nextId = 1;

        Ctx(SnapshotRecorder rec) {
            this.rec = rec;
        }
    }
}
