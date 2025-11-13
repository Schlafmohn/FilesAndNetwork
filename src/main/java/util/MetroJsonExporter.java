package util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import model.MetroLine;
import model.MetroStation;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MetroJsonExporter {
    private final ObjectMapper mapper = new ObjectMapper();

    public void exportMap(String path, List<MetroLine> lines, Map<String, List<String>> stations) throws IOException {
        ObjectNode node = mapper.createObjectNode();
        ObjectNode stationsNode = node.putObject("stations");
        ArrayNode linesArray = node.putArray("lines");

        for (Map.Entry<String, List<String>> entry : stations.entrySet()) {
            ArrayNode arrayNode = stationsNode.putArray(entry.getKey());
            entry.getValue().forEach(arrayNode::add);
        }

        for (MetroLine line : lines) {
            ObjectNode lineNode = linesArray.addObject();
            lineNode.put("number", line.number());
            lineNode.put("name", line.name());
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(Path.of(path).toFile(), node);
    }

    public void exportStations(String path, List<MetroLine> lines, List<MetroStation> stations, Map<String, Double> depths, Map<String, Set<LocalDate>> dates) throws IOException {
        Map<String, String> numberToName = new HashMap<>();
        for (MetroLine line : lines) numberToName.put(line.number(), line.name());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        ObjectNode node = mapper.createObjectNode();
        ArrayNode stationsArrays = node.putArray("stations");

        for (MetroStation station : stations) {
            ObjectNode stationNode = new ObjectNode(JsonNodeFactory.instance);
            stationNode.put("name", station.name());
            stationNode.put("line", numberToName.getOrDefault(station.lineNumber(), station.lineNumber()));
            stationNode.put("hasConnection", station.hasConnection());

            Set<LocalDate> date = dates.get(station.name());
            if (date != null && date.size() == 1) stationNode.put("date", date.iterator().next().format(formatter));

            Double depth = depths.get(station.name());
            if (depth != null) stationNode.put("depth", depth);

            stationsArrays.add(stationNode);
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(Path.of(path).toFile(), node);
    }
}
