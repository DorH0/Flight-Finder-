package com.hit.server;

import java.util.HashMap;
import java.util.Map;

public class Headers {
    private final Map<String, String> headers = new HashMap<>();

    public Headers(String action) {
        headers.put("action", action);
    }

    public String getAction() {
        return headers.get("action");
    }

    public void setHeader(String key, String value) {
        headers.put(key, value);
    }

    public String getHeader(String key) {
        return headers.get(key);
    }

    @Override
    public String toString() {
        return "Headers{" + headers + "}";
    }
}