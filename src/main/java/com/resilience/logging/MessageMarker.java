package com.resilience.logging;

import net.logstash.logback.marker.LogstashMarker;
import tools.jackson.core.JsonGenerator;

public class MessageMarker extends LogstashMarker {

    private final Object payload;

    public MessageMarker(Object payload) {
        super("MESSAGE");
        this.payload = payload;
    }

    @Override
    public void writeTo(JsonGenerator generator) {
        generator.writePOJOProperty("message", payload);
    }
}
