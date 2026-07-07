package com.xius.librarybuilder.model;

import java.util.HashMap;
import java.util.Map;

public class AgentContext {

    private ParsedIntent intent;

    private Map<String,Object> data = new HashMap<>();

    public ParsedIntent getIntent() {
        return intent;
    }

    public void setIntent(ParsedIntent intent) {
        this.intent = intent;
    }

    public Map<String,Object> getData() {
        return data;
    }

    public void put(String key,Object value) {
        data.put(key,value);
    }
}