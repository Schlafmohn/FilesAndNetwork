package parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class DateCsvParser {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public Map<String, Set<LocalDate>> parse(Path path) throws IOException {
        List<String> raws = Files.readAllLines(path);
        Map<String, Set<LocalDate>> dates = new HashMap<>();

        for (String raw : raws) {
            String[] split = raw.split(",");
            String name = split[0].trim();
            String dateString = split[1].trim();

            Optional<LocalDate> parsed = parseDate(dateString);
            if (parsed.isEmpty()) continue;

            LocalDate date = parsed.get();
            dates.computeIfAbsent(name, _ -> new HashSet<>()).add(date);
        }

        return dates;
    }

    private Optional<LocalDate> parseDate(String dateString) {
        try {
            return Optional.of(LocalDate.parse(dateString, formatter));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
