package io.maestro3.schedule.engine.utils.internal;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.maestro3.schedule.engine.exception.ScheduleJsonParsingException;

public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN, true)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
            .configure(DeserializationFeature.FAIL_ON_MISSING_EXTERNAL_TYPE_ID_PROPERTY, false)
            .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
            .disable(SerializationFeature.INDENT_OUTPUT)
            .registerModule(new JodaModule())
            .registerModule(new JavaTimeModule());

    private JsonUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static <T> T parseJson(final String json, final JavaType javaType) {
        if (json == null) {
            return null;
        }
        try {
            return MAPPER.readValue(json, javaType);
        } catch (Exception e) {
            throw new ScheduleJsonParsingException("Failed to parse json", e);
        }
    }

    public static JavaType constructParametricType(final Class<?> parametrized, final Class<?>... parameterClasses) {
        return MAPPER.getTypeFactory().constructParametricType(parametrized, parameterClasses);
    }
}
