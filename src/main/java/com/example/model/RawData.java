package com.example.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class RawData {

    private final Map<String, String> attributes =
            new LinkedHashMap<>();

    public void addAttribute(String name, String value) {
        attributes.put(name, value);
    }

    public String getAttribute(String name) {
        return attributes.get(name);
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public int getColumnCount() {
        return attributes.size();
    }
}
