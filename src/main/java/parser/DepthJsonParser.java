package parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class DepthJsonParser {
    private final ObjectMapper mapper = new ObjectMapper();

    public Map<String, Double> parse(Path path) throws IOException {
        String raw = Files.readString(path);
        JsonNode node = mapper.readTree(raw);
        Map<String, Double> depths = new HashMap<>();

        for (JsonNode item : node) {
            String name = item.get("station_name").asText();
            String depthString = item.get("depth").asText();

            Optional<Double> parsed = parseDepth(depthString);
            if (parsed.isEmpty()) continue;

            double depth = parsed.get();
            depths.merge(name, depth, Math::min);
        }

        return depths;
    }

    private Optional<Double> parseDepth(String depthString) {
        depthString = depthString.replace(",", ".");

        try {
            return Optional.of(Double.parseDouble(depthString));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
