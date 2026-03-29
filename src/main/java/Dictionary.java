//package main.java;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Dictionary {

    private static final Logger logger = LogManager.getLogger(Dictionary.class);
    private static final String FILE_NAME = "dictionary.txt";

    private final Map<String, String> terms = new ConcurrentHashMap<>();

    public Dictionary() {
        loadFromFile();
    }

    public void addTerm(String term, String definition) {
        terms.put(term.toLowerCase(), definition);
        saveToFile();
    }

    public String getDefinition(String term) {
        return terms.get(term.toLowerCase());
    }

    public boolean containsTerm(String term) {
        return terms.containsKey(term.toLowerCase());
    }

    public void deleteTerm(String term) {
        terms.remove(term.toLowerCase());
        saveToFile();
    }

    public Map<String, String> getAllTerms() {
        return new TreeMap<>(terms);
    }

    public void loadFromFile() {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) {
            logger.info("Файл словаря не найден, будет создан при первом сохранении");
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("::", 2);
                if (parts.length == 2) {
                    terms.put(parts[0].toLowerCase(), parts[1]);
                    count++;
                } else {
                    logger.warn("Некорректная строка в файле: {}", line);
                }
            }
            logger.info("Загружено {} терминов из файла {}", count, FILE_NAME);
        } catch (IOException e) {
            logger.error("Ошибка при загрузке файла словаря", e);
        }
    }

    public void saveToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_NAME))) {
            for (Map.Entry<String, String> entry : terms.entrySet()) {
                writer.write(entry.getKey() + "::" + entry.getValue());
                writer.newLine();
            }
            logger.info("Сохранено {} терминов в файл {}", terms.size(), FILE_NAME);
        } catch (IOException e) {
            logger.error("Ошибка при сохранении файла словаря", e);
        }
    }
}