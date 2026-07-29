package com.resilience.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Context;
import net.logstash.logback.composite.AbstractFieldJsonProvider;
import net.logstash.logback.composite.JsonWritingUtils;
import tools.jackson.core.JsonGenerator;

public class ComponentNameJsonProvider extends AbstractFieldJsonProvider<ILoggingEvent> {

    private static final String DEFAULT_COMPONENT_NAME = "msa-base-resilience";

    public ComponentNameJsonProvider() {
        setFieldName("component_name");
    }

    @Override
    public void writeTo(JsonGenerator generator, ILoggingEvent event) {
        Context context = getContext();
        String componentName = context != null ? context.getProperty("componentName") : null;
        if (componentName == null || componentName.isBlank()) {
            componentName = DEFAULT_COMPONENT_NAME;
        }
        JsonWritingUtils.writeStringField(generator, getFieldName(), componentName);
    }
}
