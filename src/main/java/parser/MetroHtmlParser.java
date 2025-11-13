package parser;

import model.MetroLine;
import model.MetroStation;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class MetroHtmlParser {
    public Document fetch() throws IOException {
        String url = "https://skillbox-java.github.io/";
        return Jsoup.connect(url).get();
    }

    public List<MetroLine> parseLines(Document document) {
        List<MetroLine> lines = new ArrayList<>();
        Elements lineElements = document.select("#metrodata .js-metro-line");

        for (Element element : lineElements) {
            String number = element.attr("data-line").trim();
            String name = element.text().trim();
            lines.add(new MetroLine(number, name));
        }

        return lines;
    }

    public List<MetroStation> parseStation(Document document) {
        List<MetroStation> stations = new ArrayList<>();
        Elements lineElements = document.select("#metrodata .js-metro-stations");

        for (Element higherElement : lineElements) {
            String lineNumber = higherElement.attr("data-line").trim();
            Elements stationsElements = higherElement.select("p.single-station");

            for (Element lowerElement : stationsElements) {
                String name = lowerElement.select("span.name").text().trim();
                boolean hasConnection = !lowerElement.select("span.t-icon-metroln").isEmpty();
                stations.add(new MetroStation(name, lineNumber, hasConnection));
            }
        }

        return stations;
    }

    public Map<String, List<String>> stationsByLines(Document document) {
        return parseStation(document).stream()
                .collect(Collectors.groupingBy(
                        MetroStation::lineNumber,
                        HashMap::new,
                        Collectors.mapping(
                                MetroStation::name,
                                Collectors.collectingAndThen(Collectors.toList(), ArrayList::new)
                        )
                ));
    }
}
