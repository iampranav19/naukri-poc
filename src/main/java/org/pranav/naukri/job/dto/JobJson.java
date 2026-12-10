package org.pranav.naukri.job.dto;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/** requirements/benefits are stored in the jobs table as JSON array text, e.g. ["Java", "Spring"]. */
final class JobJson {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() { };

    private JobJson() {
    }

    static List<String> toList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return JSON.readValue(json, STRING_LIST);
        } catch (JacksonException e) {
            return List.of(json);
        }
    }

    static String toJson(List<String> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return JSON.writeValueAsString(values.stream().map(String::trim).filter(v -> !v.isEmpty()).toList());
    }
}
