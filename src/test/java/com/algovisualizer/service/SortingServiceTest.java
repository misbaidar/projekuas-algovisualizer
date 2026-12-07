package com.algovisualizer.service;

import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.model.StepSnapshot;
import com.algovisualizer.source.CodeLibrary;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingServiceTest {

    @Test
    void shiftSnapshotsMoveValuesWithoutShowingDuplicates() {
        SimulationResponse response = new SortingService().simulate("PRESET", List.of());
        List<Integer> expectedValues = new ArrayList<>(SortingService.PRESET);
        expectedValues.sort(Integer::compareTo);

        List<StepSnapshot> snapshots = response.getSnapshots();
        int shiftCount = 0;
        for (StepSnapshot snapshot : snapshots) {
            if (snapshot.getActiveLine() != CodeLibrary.InsertionSort.SHIFT) {
                continue;
            }

            shiftCount++;
            Map<?, ?> state = (Map<?, ?>) snapshot.getState();
            List<?> rawArray = (List<?>) state.get("array");
            List<Integer> array = new ArrayList<>();
            for (Object value : rawArray) {
                array.add((Integer) value);
            }
            List<Integer> actualValues = new ArrayList<>(array);
            actualValues.sort(Integer::compareTo);
            assertEquals(expectedValues, actualValues);
        }

        assertTrue(shiftCount > 0);
        Map<?, ?> finalState = (Map<?, ?>) snapshots.get(snapshots.size() - 1).getState();
        assertEquals(expectedValues, finalState.get("array"));
    }
}
