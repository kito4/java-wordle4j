package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary loadDictionary(String fileName) throws WordleProgramException {
        List<String> rawWords = readWords(fileName);
        log.println("[WordleDictionaryLoader] Из файла " + fileName + " прочитано строк: " + rawWords.size());
        return new WordleDictionary(rawWords, log);
    }

    private List<String> readWords(String fileName) throws WordleProgramException {
        List<String> rawWords = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(fileName, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                rawWords.add(line);
                line = reader.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new WordleDictionaryNotFoundException("Файл словаря не найден: " + fileName, e);
        } catch (IOException e) {
            throw new WordleProgramException("Не удалось прочитать файл словаря: " + fileName, e);
        }
        return rawWords;
    }
}
