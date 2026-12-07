package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.source.CodeLibrary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu 1 - Insertion Sort. Menjalankan algoritma penuh sambil merekam setiap
 * perubahan state ke dalam snapshot (Snapshot Pattern).
 */
@Service
public class SortingService {

    public static final List<Integer> PRESET = List.of(34, 12, 45, 9, 27, 18);
    public static final int MAX_ITEMS = 10;
    public static final int MIN_VALUE = 1;
    public static final int MAX_VALUE = 99;

    public SimulationResponse simulate(String mode, List<?> rawData) {
        List<Integer> input = resolveInput(mode, rawData);
        int[] arr = new int[input.size()];
        for (int i = 0; i < input.size(); i++) {
            arr[i] = input.get(i);
        }

        SnapshotRecorder rec = new SnapshotRecorder();
        int n = arr.length;

        rec.record(CodeLibrary.InsertionSort.N_INIT,
                "Inisialisasi: n = " + n + " elemen. Bagian terurut dimulai dari indeks 0.",
                state(arr, 1), ptr(), List.of());

        for (int i = 1; i < n; i++) {
            rec.record(CodeLibrary.InsertionSort.FOR_I,
                    "Iterasi i = " + i + ": arr[" + i + "] = " + arr[i]
                            + " akan disisipkan ke bagian terurut (indeks 0–" + (i - 1) + ").",
                    state(arr, i), ptr("i", i), List.of(i));

            int key = arr[i];
            rec.record(CodeLibrary.InsertionSort.KEY,
                    "key = arr[" + i + "] = " + key + " disimpan dulu agar nilainya tidak tertimpa.",
                    state(arr, i), ptr("i", i, "key", key), List.of(i));

            int j = i - 1;
            rec.record(CodeLibrary.InsertionSort.J_INIT,
                    "j = i - 1 = " + j + ". Bandingkan key dengan elemen di kirinya.",
                    state(arr, i), ptr("i", i, "j", j, "key", key, "keyPosition", i), List.of(i));

            while (true) {
                boolean inBounds = j >= 0;
                boolean needShift = inBounds && arr[j] > key;

                String description;
                if (!inBounds) {
                    description = "j = " + j + " (di luar batas kiri), kondisi while gagal. "
                            + "Posisi sisip untuk key sudah ditemukan.";
                } else if (!needShift) {
                    description = "Bandingkan arr[" + j + "] = " + arr[j] + " dengan key = " + key
                            + " → arr[" + j + "] ≤ key, tidak perlu digeser.";
                } else {
                    description = "Bandingkan arr[" + j + "] = " + arr[j] + " dengan key = " + key
                            + " → lebih besar, geser ke kanan.";
                }

                rec.record(CodeLibrary.InsertionSort.WHILE, description, state(arr, i),
                        ptr("i", i, "j", j, "key", key, "keyPosition", j + 1),
                        inBounds ? List.of(j, j + 1) : List.of(j + 1));

                if (!needShift) {
                    break;
                }

                int moved = arr[j];
                arr[j + 1] = arr[j];
                arr[j] = key;
                rec.record(CodeLibrary.InsertionSort.SHIFT,
                        "arr[" + (j + 1) + "] = " + moved + " digeser ke kanan dan key = " + key
                                + " mengisi slot arr[" + j + "].",
                        state(arr, i), ptr("i", i, "j", j, "key", key, "keyPosition", j),
                        List.of(j, j + 1));

                j--;
                rec.record(CodeLibrary.InsertionSort.J_DEC,
                        "j--  →  j = " + j + ".",
                        state(arr, i), ptr("i", i, "j", j, "key", key, "keyPosition", j + 1),
                        List.of(j + 1));
            }

            int slot = j + 1;
            arr[slot] = key;
            rec.record(CodeLibrary.InsertionSort.PLACE,
                    "arr[" + slot + "] = key = " + key + ". Indeks 0–" + i + " sekarang terurut.",
                    state(arr, i + 1), ptr("i", i, "j", slot, "key", key, "keyPosition", slot),
                    List.of(slot));
        }

        List<Object> allIndexes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            allIndexes.add(i);
        }
        rec.record(CodeLibrary.InsertionSort.DONE,
                "Selesai! Array terurut: " + Arrays.toString(arr) + ".",
                state(arr, n), ptr(), allIndexes);

        SimulationResponse response = new SimulationResponse();
        response.setMenu("insertion-sort");
        response.setSourceCode(CodeLibrary.INSERTION_SORT);
        response.setCodeLanguage("java");
        response.setSnapshots(rec.getSnapshots());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("algorithm", "Insertion Sort");
        meta.put("mode", normalizeMode(mode));
        meta.put("input", new ArrayList<>(input));
        meta.put("preset", PRESET);
        meta.put("maxItems", MAX_ITEMS);
        meta.put("minValue", MIN_VALUE);
        meta.put("maxValue", MAX_VALUE);
        response.setMeta(meta);

        return response;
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

    private List<Integer> resolveInput(String mode, List<?> rawData) {
        if ("PRESET".equals(normalizeMode(mode))) {
            return new ArrayList<>(PRESET);
        }
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException("Input manual masih kosong. Masukkan 1–" + MAX_ITEMS + " angka (1–99).");
        }
        if (rawData.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Maksimal " + MAX_ITEMS + " angka, kamu memasukkan "
                    + rawData.size() + " angka.");
        }
        List<Integer> values = new ArrayList<>();
        for (Object raw : rawData) {
            Integer value = toInt(raw);
            if (value == null) {
                throw new IllegalArgumentException("Nilai '" + raw + "' bukan angka bulat. Gunakan angka 1–99.");
            }
            if (value < MIN_VALUE || value > MAX_VALUE) {
                throw new IllegalArgumentException("Nilai " + value + " di luar batas " + MIN_VALUE + "–" + MAX_VALUE + ".");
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

    private Map<String, Object> state(int[] arr, int sortedUntil) {
        Map<String, Object> state = new LinkedHashMap<>();
        List<Integer> copy = new ArrayList<>(arr.length);
        for (int value : arr) {
            copy.add(value);
        }
        state.put("array", copy);
        state.put("sortedUntil", sortedUntil);
        state.put("length", arr.length);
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
