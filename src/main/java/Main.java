import model.MetroLine;
import model.MetroStation;
import org.jsoup.nodes.Document;
import parser.DateCsvParser;
import parser.DepthJsonParser;
import parser.MetroHtmlParser;
import util.FileFinder;
import util.MetroJsonExporter;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        // класс парсинга веб-страницы
        MetroHtmlParser htmlParser = new MetroHtmlParser();
        Document document = htmlParser.fetch();
        List<MetroLine> lines = htmlParser.parseLines(document);
        List<MetroStation> stations = htmlParser.parseStation(document);
        lines.forEach(System.out::println);
        stations.forEach(System.out::println);
        System.out.println();

        // класс поиска файлов в папках
        String path = "./data";
        FileFinder finder = new FileFinder();
        List<Path> jsonFiles = finder.findJson(path);
        List<Path> csvFiles = finder.findCsv(path);
        jsonFiles.forEach(System.out::println);
        csvFiles.forEach(System.out::println);
        System.out.println();

        // класс парсинга файлов формата json
        DepthJsonParser jsonParser = new DepthJsonParser();
        Map<String, Double> depths = new HashMap<>();

        for (Path file : jsonFiles) {
            Map<String, Double> depth = jsonParser.parse(file);
            depth.forEach((k, v) -> depths.merge(k, v, Math::min));
        }

        // класс парсинга файлов формата csv
        DateCsvParser csvParser = new DateCsvParser();
        Map<String, Set<LocalDate>> dates = new HashMap<>();

        for (Path file : csvFiles) {
            Map<String, Set<LocalDate>> date = csvParser.parse(file);
            date.forEach((k, v) -> new ArrayList<>(v));
        }

        // класс, который создает и записывает на диск два json-файла
        MetroJsonExporter exporter = new MetroJsonExporter();
        exporter.exportMap(path.concat("/map.json"), lines, htmlParser.stationsByLines(document));
        exporter.exportStations(path.concat("/stations.json"), lines, stations, depths, dates);
    }
}
