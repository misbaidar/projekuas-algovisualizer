package com.algovisualizer.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Satu langkah eksekusi algoritma. Inilah unit yang diputar oleh playback engine
 * di frontend (play / pause / next / prev / reset).
 */
public class StepSnapshot {

    /** Urutan langkah, dimulai dari 1. */
    private int stepNumber;

    /** Nomor baris kode Java (1-based) yang sedang dieksekusi. */
    private int activeLine;

    /** Penjelasan langkah dalam Bahasa Indonesia. */
    private String description;

    /** Kondisi struktur data saat itu (array, list, tree, hash table, graph + queue). */
    private Object state;

    /** Posisi indeks/variabel bantu: i, j, key, head, curr, front, ... */
    private Map<String, Object> pointers = new LinkedHashMap<>();

    /** Elemen/node yang sedang dibandingkan, digeser, atau ditemukan. */
    private List<Object> highlightedIds = new ArrayList<>();

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public int getActiveLine() {
        return activeLine;
    }

    public void setActiveLine(int activeLine) {
        this.activeLine = activeLine;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Object getState() {
        return state;
    }

    public void setState(Object state) {
        this.state = state;
    }

    public Map<String, Object> getPointers() {
        return pointers;
    }

    public void setPointers(Map<String, Object> pointers) {
        this.pointers = pointers;
    }

    public List<Object> getHighlightedIds() {
        return highlightedIds;
    }

    public void setHighlightedIds(List<Object> highlightedIds) {
        this.highlightedIds = highlightedIds;
    }
}
