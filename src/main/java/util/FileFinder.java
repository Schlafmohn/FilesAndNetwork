package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileFinder {
    public List<Path> findJson(String path) throws IOException {
        return find(path, ".json");
    }

    public List<Path> findCsv(String path) throws IOException {
        return find(path, ".csv");
    }

    public List<Path> find(String path, String extension) throws IOException {
        try (Stream<Path> sources = Files.walk(Paths.get(path))) {
            return sources.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().endsWith(extension))
                    .collect(Collectors.toList());
        }
    }
}
