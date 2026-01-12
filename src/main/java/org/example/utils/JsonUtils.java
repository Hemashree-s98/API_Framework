package org.example.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for JSON operations.
 */
public class JsonUtils {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .configure(SerializationFeature.INDENT_OUTPUT, true);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Convert object to JSON string.
     */
    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            logger.error("Error converting object to JSON", e);
            return null;
        }
    }

    /**
     * Convert JSON string to object.
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            logger.error("Error converting JSON to object", e);
            return null;
        }
    }


    /**
     * Validate JSON string.
     */
    public static boolean isValidJson(String json) {
        try {
            JsonParser.parseString(json);
            return true;
        } catch (Exception e) {
            logger.error("Invalid JSON: {}", json, e);
            return false;
        }
    }

    public static String prettyPrintJson(String json) {
        try {
            Object jsonObj = mapper.readValue(json, Object.class);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObj);
        } catch (Exception e) {
            return json; // fallback
        }
    }


    // ⭐ Add this method ⭐
    public static String readJsonValue(String json, String key) {
        try {
            JsonNode node = mapper.readTree(json);
            JsonNode value = node.get(key);
            return value != null ? value.asText() : null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read JSON value for key: " + key, e);
        }
    }


    /**
     * Extract value from JSON using path (e.g., "user.name").
     */
    public static Object getValueFromJson(String json, String path) {
        try {
            JsonElement element = JsonParser.parseString(json);
            String[] keys = path.split("\\.");

            for (String key : keys) {
                if (element.isJsonObject()) {
                    element = element.getAsJsonObject().get(key);
                } else {
                    return null;
                }
            }

            return element;
        } catch (Exception e) {
            logger.error("Error extracting value from JSON", e);
            return null;
        }
    }
}

