package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu 2 - Set / Himpunan dengan array manual (ceritanya {@code String[] data}
 * + {@code size}). Keunikan item dijaga lewat pencarian linear satu per satu,
 * bukan lewat library koleksi, supaya setiap baris kode di panel tracer benar-benar
 * dijalankan oleh simulasi.
 */
@Service
public class SetService {

    public static final List<String> PRESET = List.of("A", "B", "A", "C", "B", "D");
    public static final int MAX_ITEMS = 8;
    public static final int CAPACITY = 100;

    public SimulationResponse simulate(String mode, List<?> rawData) {
        List<String> input = resolveInput(mode, rawData);

        SnapshotRecorder rec = new SnapshotRecorder();
        List<String> queue = new ArrayList<>(input);
        List<String> set = new ArrayList<>();
        List<String> rejected = new ArrayList<>();

        rec.record(CodeLibrary.SetDemo.INIT_DATA,
                "Inisialisasi: String[] data = new String[" + CAPACITY + "] dan size = 0, set masih kosong. "
                        + "Antrean berisi " + queue.size() + " item yang akan diproses satu per satu.",
                state(queue, -1, set, rejected), ptr(), List.of());

        rec.record(CodeLibrary.SetDemo.INIT_REJECTED,
                "List rejected disiapkan untuk menampung item duplikat yang ditolak.",
                state(queue, -1, set, rejected), ptr("action", "INIT"), List.of());

        for (int i = 0; i < queue.size(); i++) {
            String item = queue.get(i);

            rec.record(CodeLibrary.SetDemo.FOR_EACH,
                    "Ambil item ke-" + (i + 1) + " dari antrean: \"" + item + "\". "
                            + "Panggil contains(\"" + item + "\") untuk memeriksa isi array secara manual.",
                    state(queue, i, set, rejected),
                    ptr("currentItem", item, "action", "CHECK"), List.of(item));

            /* ------------------------------------- pencarian linear (manual) */
            boolean exists = false;
            for (int j = 0; j < set.size(); j++) {
                boolean same = set.get(j).equals(item);
                rec.record(CodeLibrary.SetDemo.CONTAINS_LOOP,
                        "for (i = " + j + "): bandingkan data[" + j + "] = \"" + set.get(j)
                                + "\" dengan \"" + item + "\" → " + (same ? "SAMA, lanjut ke baris return true." : "tidak sama, i++."),
                        state(queue, i, set, rejected),
                        ptr("currentItem", item, "action", "CHECK", "index", j), List.of(item));
                if (same) {
                    exists = true;
                    rec.record(CodeLibrary.SetDemo.CONTAINS_MATCH,
                            "data[" + j + "] == \"" + item + "\" → contains() mengembalikan true, item sudah ada di dalam set.",
                            state(queue, i, set, rejected),
                            ptr("currentItem", item, "action", "CHECK", "index", j), List.of(item));
                    break;
                }
            }

            rec.record(CodeLibrary.SetDemo.CONTAINS,
                    exists
                            ? "contains(\"" + item + "\") = true setelah memeriksa " + (countChecked(set, item))
                            + " elemen. Item duplikat, penambahan akan ditolak."
                            : "contains(\"" + item + "\") = false setelah memeriksa seluruh " + set.size()
                            + " elemen (size = " + set.size() + "). Item belum ada, item boleh dimasukkan.",
                    state(queue, i, set, rejected),
                    ptr("currentItem", item, "action", exists ? "REJECT" : "CHECK"), List.of(item));

            if (exists) {
                rejected.add(item);
                rec.record(CodeLibrary.SetDemo.REJECT,
                        "DITOLAK: \"" + item + "\" duplikat. rejected.add(\"" + item
                                + "\") dicatat, array data tidak berubah (size tetap " + set.size() + ").",
                        state(queue, i, set, rejected),
                        ptr("currentItem", item, "action", "REJECT"), List.of(item));
            } else {
                rec.record(CodeLibrary.SetDemo.ADD,
                        "add(\"" + item + "\") dipanggil karena item belum ada di dalam array.",
                        state(queue, i, set, rejected),
                        ptr("currentItem", item, "action", "ADD"), List.of(item));

                int slot = set.size();
                set.add(item);
                rec.record(CodeLibrary.SetDemo.ADD_STORE,
                        "data[" + slot + "] = \"" + item + "\" lalu size++ menjadi " + set.size()
                                + ". Set kini berisi " + set.size() + " item unik: " + set + ".",
                        state(queue, i, set, rejected),
                        ptr("currentItem", item, "action", "ADD", "index", slot), List.of(item));
            }
        }

        List<Object> allItems = new ArrayList<>(set);
        rec.record(CodeLibrary.SetDemo.DONE,
                "Selesai! printResult() mencetak SET = " + set + " (" + set.size() + " item unik, size = "
                        + set.size() + ") dan " + rejected.size() + " item ditolak"
                        + (rejected.isEmpty() ? "" : ": " + rejected) + ").",
                state(queue, queue.size(), set, rejected), ptr("action", "DONE"), allItems);

        SimulationResponse response = new SimulationResponse();
        response.setMenu("set");
        response.setSourceCode(CodeLibrary.SET_BUILD);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Set / Himpunan (Array Manual)");
        meta.put("mode", normalizeMode(mode));
        meta.put("input", new ArrayList<>(input));
        meta.put("preset", PRESET);
        meta.put("maxItems", MAX_ITEMS);
        response.setMeta(meta);

        return response;
    }

    /** Jumlah elemen yang dipindai sampai item ditemukan (dipakai untuk deskripsi). */
    private int countChecked(List<String> set, String item) {
        for (int i = 0; i < set.size(); i++) {
            if (set.get(i).equals(item)) {
                return i + 1;
            }
        }
        return set.size();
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

    private List<String> resolveInput(String mode, List<?> rawData) {
        if ("PRESET".equals(normalizeMode(mode))) {
            return new ArrayList<>(PRESET);
        }
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException(
                    "Input manual masih kosong. Masukkan 1–" + MAX_ITEMS + " item dipisahkan koma.");
        }
        if (rawData.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Maksimal " + MAX_ITEMS + " item, kamu memasukkan "
                    + rawData.size() + " item.");
        }

        List<String> items = new ArrayList<>();
        for (Object raw : rawData) {
            if (raw == null) {
                throw new IllegalArgumentException("Ada item kosong. Isi setiap item dengan teks atau angka.");
            }
            String item = String.valueOf(raw).trim();
            if (item.isEmpty()) {
                throw new IllegalArgumentException("Ada item kosong. Isi setiap item dengan teks atau angka.");
            }
            items.add(item);
        }
        return items;
    }

    // --------------------------------------------------------------- helper

    private Map<String, Object> state(List<String> queue, int cursor,
                                      List<String> set, List<String> rejected) {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("queue", new ArrayList<>(queue));
        state.put("set", new ArrayList<>(set));
        state.put("rejected", new ArrayList<>(rejected));
        state.put("cursor", cursor);
        state.put("size", set.size());
        return state;
    }

    private Map<String, Object> ptr(Object... keyValues) {
        Map<String, Object> pointers = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            pointers.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return pointers;
    }
}
