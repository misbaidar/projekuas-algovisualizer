package com.algovisualizer.service;

import com.algovisualizer.model.StepSnapshot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pencatat langkah bersama semua menu. Step number otomatis berurutan mulai 1.
 */
public class SnapshotRecorder {

    private final List<StepSnapshot> snapshots = new ArrayList<>();

    public void record(int activeLine,
                       String description,
                       Object state,
                       Map<String, Object> pointers,
                       List<Object> highlightedIds) {
        StepSnapshot snapshot = new StepSnapshot();
        snapshot.setStepNumber(snapshots.size() + 1);
        snapshot.setActiveLine(activeLine);
        snapshot.setDescription(description);
        snapshot.setState(state);
        snapshot.setPointers(pointers == null ? new LinkedHashMap<>() : pointers);
        snapshot.setHighlightedIds(highlightedIds == null ? new ArrayList<>() : highlightedIds);
        snapshots.add(snapshot);
    }

    public List<StepSnapshot> getSnapshots() {
        return snapshots;
    }
}
