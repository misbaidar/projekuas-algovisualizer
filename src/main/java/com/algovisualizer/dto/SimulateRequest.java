package com.algovisualizer.dto;

import java.util.List;
import java.util.Map;

/**
 * Body permintaan simulasi.
 * mode = "PRESET" | "MANUAL"; data diabaikan bila mode PRESET.
 * options berisi pilihan tambahan per menu, mis. { "operation": "APPEND" }.
 */
public class SimulateRequest {

    private String mode = "PRESET";
    private List<Object> data;
    private Map<String, String> options;

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public List<Object> getData() {
        return data;
    }

    public void setData(List<Object> data) {
        this.data = data;
    }

    public Map<String, String> getOptions() {
        return options;
    }

    public void setOptions(Map<String, String> options) {
        this.options = options;
    }
}
