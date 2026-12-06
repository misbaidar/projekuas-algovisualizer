package com.algovisualizer.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Respons tunggal untuk satu simulasi: kode sumber yang ditampilkan di panel kanan
 * plus seluruh snapshot langkah yang akan diputar frontend.
 */
public class SimulationResponse {

    private String menu;
    private String sourceCode;
    private String codeLanguage = "java";
    private List<StepSnapshot> snapshots = new ArrayList<>();
    private Map<String, Object> meta = new LinkedHashMap<>();

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getCodeLanguage() {
        return codeLanguage;
    }

    public void setCodeLanguage(String codeLanguage) {
        this.codeLanguage = codeLanguage;
    }

    public List<StepSnapshot> getSnapshots() {
        return snapshots;
    }

    public void setSnapshots(List<StepSnapshot> snapshots) {
        this.snapshots = snapshots;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }
}
