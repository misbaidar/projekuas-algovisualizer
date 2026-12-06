package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Menu 6 - Graf BFS. Graf disimpan sebagai adjacency list (undirected), lalu
 * ditelusuri dengan Queue + Visited. Snapshot merekam enqueue, dequeue,
 * kunjungan simpul baru, edge yang dilewati, dan urutan penelusuran.
 *
 * state  : { start, size, nodes:[{id, depth, visited, inQueue}], edges:[{from,to,tree}],
 *            queue:[id], visited:[id], order:[id], current, activeEdge }
 * pointer: current, front, next, queueSize, visitedCount
 */
@Service
public class GraphBfsService {

    public static final List<String> PRESET_NODES = List.of("A", "B", "C", "D", "E", "F");
    public static final List<String> PRESET_EDGES = List.of("A-B", "A-C", "B-D", "C-E", "D-F", "E-F");
    public static final String PRESET_START = "A";
    public static final int MAX_EDGES = 6;

    public SimulationResponse simulate(String mode, List<?> rawData, String startOption) {
        String normMode = normalizeMode(mode);
        Graph graph = "PRESET".equals(normMode) ? presetGraph() : manualGraph(rawData);
        String start = resolveStart(startOption, graph);

        SnapshotRecorder rec = new SnapshotRecorder();
        Deque<String> queue = new ArrayDeque<>();
        Set<String> visited = new LinkedHashSet<>();
        Map<String, Integer> depth = new LinkedHashMap<>();
        List<String> order = new ArrayList<>();
        Set<String> treeEdges = new java.util.HashSet<>();

        rec.record(CodeLibrary.GraphBfsDemo.INIT,
                "Graf dibangun sebagai adjacency list: " + graph.nodes().size() + " simpul ("
                        + String.join(", ", graph.nodes()) + ") dan " + graph.edges.size()
                        + " edge tak berarah. BFS dimulai dari simpul " + start + ".",
                state(graph, start, visited, depth, queue, order, treeEdges, null, null),
                ptr("start", start, "action", "INIT"), List.of());

        queue.add(start);
        rec.record(CodeLibrary.GraphBfsDemo.START_QUEUE,
                "queue.add(" + start + ") → simpul awal masuk antrean di posisi FRONT.",
                state(graph, start, visited, depth, queue, order, treeEdges, start, null),
                ptr("start", start, "front", start, "queueSize", queue.size(), "action", "START"),
                List.of(start));

        visited.add(start);
        depth.put(start, 0);
        rec.record(CodeLibrary.GraphBfsDemo.START_VISIT,
                "visited.add(" + start + ") → " + start + " ditandai visited dengan depth 0.",
                state(graph, start, visited, depth, queue, order, treeEdges, start, null),
                ptr("start", start, "front", start, "queueSize", queue.size(),
                        "visitedCount", visited.size(), "action", "START"),
                List.of(start));

        while (!queue.isEmpty()) {
            String curr = queue.poll();

            rec.record(CodeLibrary.GraphBfsDemo.POLL,
                    "curr = queue.poll() → " + curr + " keluar dari antrean dan siap diproses."
                            + (queue.isEmpty() ? " Antrean sekarang kosong." : " FRONT sekarang " + queue.peek() + "."),
                    state(graph, start, visited, depth, queue, order, treeEdges, curr, null),
                    ptr("current", curr, "front", queue.peek(), "queueSize", queue.size(),
                            "visitedCount", visited.size(), "action", "DEQUEUE"),
                    List.of(curr));

            order.add(curr);
            rec.record(CodeLibrary.GraphBfsDemo.ORDER,
                    "order.add(" + curr + ") → " + curr + " menjadi simpul ke-" + order.size()
                            + " dalam urutan BFS.",
                    state(graph, start, visited, depth, queue, order, treeEdges, curr, null),
                    ptr("current", curr, "front", queue.peek(), "queueSize", queue.size(),
                            "visitedCount", visited.size(), "action", "ORDER"),
                    List.of(curr));

            for (String next : graph.adjacency.getOrDefault(curr, List.of())) {
                rec.record(CodeLibrary.GraphBfsDemo.CHECK,
                        "Tetangga " + next + " dari " + curr + ": "
                                + (visited.contains(next)
                                ? "sudah visited → dilewati, tidak di-enqueue ulang."
                                : "belum visited → akan dikunjungi sekarang."),
                        state(graph, start, visited, depth, queue, order, treeEdges, curr, curr + "-" + next),
                        ptr("current", curr, "next", next, "front", queue.peek(), "queueSize", queue.size(),
                                "visitedCount", visited.size(), "action", "CHECK"),
                        List.of(next));

                if (visited.contains(next)) {
                    continue;
                }

                visited.add(next);
                int nextDepth = depth.getOrDefault(curr, 0) + 1;
                depth.put(next, nextDepth);
                treeEdges.add(edgeKey(curr, next));

                rec.record(CodeLibrary.GraphBfsDemo.VISIT,
                        "visited.add(" + next + ") → " + next + " ditandai visited dengan depth " + nextDepth + ".",
                        state(graph, start, visited, depth, queue, order, treeEdges, curr, curr + "-" + next),
                        ptr("current", curr, "next", next, "front", queue.peek(), "queueSize", queue.size(),
                                "visitedCount", visited.size(), "action", "VISIT"),
                        List.of(next));

                queue.add(next);
                rec.record(CodeLibrary.GraphBfsDemo.ENQUEUE,
                        "queue.add(" + next + ") → " + next + " masuk antrean di posisi REAR (antrean: "
                                + String.join(" → ", queue) + ").",
                        state(graph, start, visited, depth, queue, order, treeEdges, curr, curr + "-" + next),
                        ptr("current", curr, "next", next, "front", queue.peek(), "queueSize", queue.size(),
                                "visitedCount", visited.size(), "action", "ENQUEUE"),
                        List.of(next));
            }
        }

        rec.record(CodeLibrary.GraphBfsDemo.DONE,
                doneText(graph, start, order),
                state(graph, start, visited, depth, queue, order, treeEdges, null, null),
                ptr("start", start, "visitedCount", visited.size(), "action", "DONE"),
                new ArrayList<>(order));

        SimulationResponse response = new SimulationResponse();
        response.setMenu("graph-bfs");
        response.setSourceCode(CodeLibrary.GRAPH_BFS);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Graf BFS (Queue + Visited)");
        meta.put("mode", normMode);
        meta.put("start", start);
        meta.put("preset", PRESET_EDGES);
        meta.put("presetStart", PRESET_START);
        meta.put("maxEdges", MAX_EDGES);
        meta.put("nodes", graph.nodes());
        meta.put("edges", new ArrayList<>(graph.edges));
        meta.put("order", new ArrayList<>(order));
        response.setMeta(meta);

        return response;
    }

    // --------------------------------------------------------------- graph

    private Graph presetGraph() {
        Graph graph = new Graph();
        for (String edge : PRESET_EDGES) {
            String[] parts = edge.split("-");
            graph.addEdge(parts[0], parts[1]);
        }
        return graph;
    }

    private Graph manualGraph(List<?> rawData) {
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException("Input manual masih kosong. Masukkan edge seperti A-B, A-C, B-D.");
        }
        if (rawData.size() > MAX_EDGES) {
            throw new IllegalArgumentException("Maksimal " + MAX_EDGES + " edge, kamu memasukkan "
                    + rawData.size() + " edge.");
        }

        Graph graph = new Graph();
        for (Object raw : rawData) {
            String token = String.valueOf(raw).trim().toUpperCase().replaceAll("\\s+", "");
            if (!token.matches("[A-F]-[A-F]")) {
                throw new IllegalArgumentException("Edge '" + raw
                        + "' tidak valid. Gunakan format A-B dengan simpul A–F.");
            }

            String[] parts = token.split("-");
            String a = parts[0];
            String b = parts[1];

            if (a.equals(b)) {
                throw new IllegalArgumentException("Edge " + token
                        + " tidak valid: simpul tidak boleh terhubung ke dirinya sendiri.");
            }
            if (graph.hasEdge(a, b)) {
                throw new IllegalArgumentException("Edge " + token + " duplikat. Cukup tulis sekali.");
            }

            graph.addEdge(a, b);
        }
        return graph;
    }

    private String resolveStart(String startOption, Graph graph) {
        if (startOption == null || startOption.isBlank()) {
            return graph.nodes().get(0);
        }

        String start = startOption.trim().toUpperCase();
        if (!start.matches("[A-F]")) {
            throw new IllegalArgumentException("Simpul awal '" + startOption
                    + "' tidak dikenal. Pilih salah satu dari A–F.");
        }
        if (!graph.adjacency.containsKey(start)) {
            throw new IllegalArgumentException("Simpul awal " + start + " tidak ada di graf (simpul: "
                    + String.join(", ", graph.nodes()) + ").");
        }
        return start;
    }

    // --------------------------------------------------------------- helper

    private String doneText(Graph graph, String start, List<String> order) {
        StringBuilder text = new StringBuilder("Selesai! Urutan BFS dari " + start + ": "
                + String.join(" → ", order) + ".");

        List<String> unreached = new ArrayList<>();
        for (String node : graph.nodes()) {
            if (!order.contains(node)) {
                unreached.add(node);
            }
        }

        text.append(" ").append(order.size()).append(" dari ").append(graph.nodes().size())
                .append(" simpul terjangkau");
        if (unreached.isEmpty()) {
            text.append(" — seluruh simpul terhubung.");
        } else {
            text.append("; belum terjangkau: ").append(String.join(", ", unreached))
                    .append(" (graf tidak terhubung dari ").append(start).append(").");
        }
        return text.toString();
    }

    private String edgeKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "-" + b : b + "-" + a;
    }

    private Map<String, Object> state(Graph graph, String start, Set<String> visited,
                                      Map<String, Integer> depth, Deque<String> queue,
                                      List<String> order, Set<String> treeEdges,
                                      String current, String activeEdge) {
        List<Object> nodes = new ArrayList<>();
        for (String id : graph.nodes()) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", id);
            node.put("visited", visited.contains(id));
            node.put("inQueue", queue.contains(id));
            node.put("depth", depth.get(id));
            node.put("current", id.equals(current));
            nodes.add(node);
        }

        List<Object> edges = new ArrayList<>();
        for (String[] edge : graph.edges) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("from", edge[0]);
            item.put("to", edge[1]);
            item.put("tree", treeEdges.contains(edgeKey(edge[0], edge[1])));
            edges.add(item);
        }

        Map<String, Object> state = new LinkedHashMap<>();
        state.put("start", start);
        state.put("size", graph.nodes().size());
        state.put("nodes", nodes);
        state.put("edges", edges);
        state.put("queue", new ArrayList<>(queue));
        state.put("visited", new ArrayList<>(visited));
        state.put("order", new ArrayList<>(order));
        state.put("current", current);
        state.put("activeEdge", activeEdge);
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

    // ---------------------------------------------------------------- model

    private static final class Graph {
        final Map<String, List<String>> adjacency = new LinkedHashMap<>();
        final List<String[]> edges = new ArrayList<>();

        void addEdge(String a, String b) {
            adjacency.computeIfAbsent(a, key -> new ArrayList<>()).add(b);
            adjacency.computeIfAbsent(b, key -> new ArrayList<>()).add(a);
            edges.add(new String[]{a, b});
        }

        boolean hasEdge(String a, String b) {
            for (String[] edge : edges) {
                if ((edge[0].equals(a) && edge[1].equals(b)) || (edge[0].equals(b) && edge[1].equals(a))) {
                    return true;
                }
            }
            return false;
        }

        List<String> nodes() {
            return new ArrayList<>(adjacency.keySet());
        }
    }
}
