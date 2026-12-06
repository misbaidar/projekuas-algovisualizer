package com.algovisualizer.controller;

import com.algovisualizer.dto.SimulateRequest;
import com.algovisualizer.model.SimulationResponse;
import com.algovisualizer.service.BstService;
import com.algovisualizer.service.GraphBfsService;
import com.algovisualizer.service.HashTableService;
import com.algovisualizer.service.LinkedListService;
import com.algovisualizer.service.SetService;
import com.algovisualizer.service.SortingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SimulationController {

    private final SortingService sortingService;
    private final SetService setService;
    private final LinkedListService linkedListService;
    private final BstService bstService;
    private final HashTableService hashTableService;
    private final GraphBfsService graphBfsService;

    public SimulationController(SortingService sortingService, SetService setService,
                                LinkedListService linkedListService, BstService bstService,
                                HashTableService hashTableService, GraphBfsService graphBfsService) {
        this.sortingService = sortingService;
        this.setService = setService;
        this.linkedListService = linkedListService;
        this.bstService = bstService;
        this.hashTableService = hashTableService;
        this.graphBfsService = graphBfsService;
    }

    /** Daftar 6 menu beserta status dan batas inputnya. */
    @GetMapping("/menus")
    public List<Map<String, Object>> menus() {
        return List.of(
                menu(1, "insertion-sort", "INSERTION SORT", "PENGURUTAN", "READY",
                        SortingService.PRESET, inputInfo("number", SortingService.MAX_ITEMS,
                                SortingService.MIN_VALUE, SortingService.MAX_VALUE,
                                "34, 12, 45, 9, 27, 18",
                                "Maks. " + SortingService.MAX_ITEMS + " angka (1–99), pisahkan dengan koma.")),
                menu(2, "set", "SET / HIMPUNAN", "ADT STATIS", "READY",
                        List.of("A", "B", "A", "C", "B", "D"),
                        inputInfo("text", 8, null, null, "A, B, A, C, B, D", "Maks. 8 item, pisahkan dengan koma.")),
                menu(3, "linked-list", "LINKED LIST", "ADT DINAMIS", "READY",
                        LinkedListService.PRESET,
                        inputInfo("number", 7, 1, 99, "10, 25, 40, 55",
                                "Maks. 7 node (angka 1–99), pisahkan dengan koma."),
                        optionInfo("operation", "OPERASI", List.of(
                                choice("APPEND", "insertLast"),
                                choice("PREPEND", "insertFirst"),
                                choice("DELETE", "deleteLast")))),
                menu(4, "bst", "BINARY SEARCH TREE", "TREE", "READY",
                        BstService.PRESET,
                        inputInfo("number", 9, 1, 99, "50, 30, 70, 20, 40, 60, 80",
                                "Maks. 9 node (angka 1–99). Mode SEARCH memakai nilai terakhir sebagai target."),
                        optionInfo("operation", "OPERASI", List.of(
                                choice("INSERT", "insert"),
                                choice("SEARCH", "search")))),
                menu(5, "hash-table", "HASH TABLE", "HASHING", "READY",
                        HashTableService.PRESET,
                        inputInfo("number", 6, 0, 99, "15, 22, 8, 19, 29",
                                "Maks. 6 angka (0–99) sebagai key. Setiap key otomatis diberi value A–F. "
                                        + "Collision → entri ditumpuk di bucket yang sama sebagai rantai "
                                        + "(separate chaining); SEARCH memakai angka terakhir sebagai target."),
                        optionInfo("operation", "OPERASI", List.of(
                                choice("INSERT", "insert"),
                                choice("SEARCH", "search")))),
                menu(6, "graph-bfs", "GRAF BFS", "GRAF", "READY",
                        GraphBfsService.PRESET_EDGES,
                        inputInfo("text", 6, null, null, "A-B, A-C, B-D, C-E, D-F, E-F",
                                "Maks. 6 edge format A-B (simpul A–F). Mode PRESET memakai edge di atas; "
                                        + "pilih simpul awal di dropdown SIMPUL AWAL."),
                        optionInfo("start", "SIMPUL AWAL", List.of(
                                choice("A", "A"), choice("B", "B"), choice("C", "C"),
                                choice("D", "D"), choice("E", "E"), choice("F", "F"))))
        );
    }

    /** Simulasi satu menu. Endpoint inti aplikasi. */
    @PostMapping("/simulate/{menu}")
    public SimulationResponse simulate(@PathVariable String menu,
                                       @RequestBody(required = false) SimulateRequest request) {
        String mode = request == null ? "PRESET" : request.getMode();
        List<?> data = request == null ? null : request.getData();
        String operation = request == null || request.getOptions() == null
                ? null
                : request.getOptions().get("operation");
        String start = request == null || request.getOptions() == null
                ? null
                : request.getOptions().get("start");

        return switch (menu) {
            case "insertion-sort" -> sortingService.simulate(mode, data);
            case "set" -> setService.simulate(mode, data);
            case "linked-list" -> linkedListService.simulate(mode, data, operation);
            case "bst" -> bstService.simulate(mode, data, operation);
            case "hash-table" -> hashTableService.simulate(mode, data, operation);
            case "graph-bfs" -> graphBfsService.simulate(mode, data, start);
            default -> throw new UnsupportedOperationException(
                    "Menu '" + menu + "' masih LOCKED (COMING SOON). Tahap berikutnya belum dikerjakan.");
        };
    }

    // --------------------------------------------------------------- helper

    private Map<String, Object> menu(int no, String id, String title, String category, String status,
                                     List<?> preset, Map<String, Object> input) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("no", no);
        item.put("id", id);
        item.put("title", title);
        item.put("category", category);
        item.put("status", status);
        item.put("preset", preset);
        item.put("input", input);
        return item;
    }

    private Map<String, Object> menu(int no, String id, String title, String category, String status,
                                     List<?> preset, Map<String, Object> input, Map<String, Object> option) {
        Map<String, Object> item = menu(no, id, title, category, status, preset, input);
        item.put("option", option);
        return item;
    }

    private Map<String, Object> optionInfo(String key, String label, List<Map<String, Object>> choices) {
        Map<String, Object> option = new LinkedHashMap<>();
        option.put("key", key);
        option.put("label", label);
        option.put("choices", choices);
        return option;
    }

    private Map<String, Object> choice(String value, String label) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("value", value);
        item.put("label", label);
        return item;
    }

    private Map<String, Object> inputInfo(String type, Integer maxItems, Integer minValue, Integer maxValue,
                                          String placeholder, String hint) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("type", type);
        info.put("maxItems", maxItems);
        info.put("minValue", minValue);
        info.put("maxValue", maxValue);
        info.put("placeholder", placeholder);
        info.put("hint", hint);
        return info;
    }

    // ------------------------------------------------------------ exception

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidation(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<Map<String, String>> handleLocked(UnsupportedOperationException ex) {
        return ResponseEntity.status(501).body(Map.of("error", ex.getMessage()));
    }
}
