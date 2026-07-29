package com.resilience.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import net.logstash.logback.composite.AbstractFieldJsonProvider;
import net.logstash.logback.composite.JsonWritingUtils;
import org.slf4j.Marker;
import tools.jackson.core.JsonGenerator;

import java.util.Iterator;
import java.util.List;

public class MessageJsonProvider extends AbstractFieldJsonProvider<ILoggingEvent> {

    public MessageJsonProvider() {
        setFieldName("message");
    }

    @Override
    public void writeTo(JsonGenerator generator, ILoggingEvent event) {
        MessageMarker messageMarker = findMessageMarker(event.getMarkerList());
        if (messageMarker != null) {
            messageMarker.writeTo(generator);
        } else {
            JsonWritingUtils.writeStringField(generator, getFieldName(), event.getFormattedMessage());
        }
    }

    private MessageMarker findMessageMarker(List<Marker> markers) {
        if (markers == null) {
            return null;
        }
        for (Marker marker : markers) {
            if (marker instanceof MessageMarker messageMarker) {
                return messageMarker;
            }
            if (marker != null && marker.hasReferences()) {
                MessageMarker nested = findMessageMarker(toList(marker.iterator()));
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private List<Marker> toList(Iterator<Marker> iterator) {
        return java.util.stream.StreamSupport.stream(
                java.util.Spliterators.spliteratorUnknownSize(iterator, java.util.Spliterator.ORDERED),
                false
        ).toList();
    }
}
