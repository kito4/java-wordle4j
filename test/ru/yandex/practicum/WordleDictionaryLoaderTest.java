package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WordleDictionaryLoaderTest {

    private static PrintWriter log;
    private WordleDictionaryLoader loader;

    @TempDir
    Path tempDir;

    @BeforeAll
    static void initLog() {
        log = new PrintWriter(System.out, true);
    }

    private Path writeDictionaryFile(String content) throws IOException {
        Path file = tempDir.resolve("dictionary.txt");
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    @Test
    void loadDictionaryReadsUtf8AndFiltersGameWords() throws Exception {
        Path file = writeDictionaryFile("Гонец\nПриём\nдомик\nабракадабра\n\n   \nкот\n");
        loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadDictionary(file.toString());

        assertEquals(5, dictionary.size());
        assertEquals(3, dictionary.gameWordsSize());
        assertTrue(dictionary.containsWord("гонец"));
        assertTrue(dictionary.containsWord("прием"));
        assertTrue(dictionary.containsWord("домик"));
    }

    @Test
    void missingFileThrowsNotFoundException() {
        loader = new WordleDictionaryLoader(log);
        String missingFile = tempDir.resolve("no-such-file.txt").toString();
        assertThrows(WordleDictionaryNotFoundException.class,
                () -> loader.loadDictionary(missingFile));
    }

    @Test
    void emptyFileThrowsEmptyDictionaryException() throws Exception {
        Path file = writeDictionaryFile("");
        loader = new WordleDictionaryLoader(log);
        assertThrows(WordleDictionaryEmptyException.class,
                () -> loader.loadDictionary(file.toString()));
    }

    @Test
    void fileWithoutGameWordsThrowsEmptyDictionaryException() throws Exception {
        Path file = writeDictionaryFile("кот\nпёс\nабракадабра\n");
        loader = new WordleDictionaryLoader(log);
        assertThrows(WordleDictionaryEmptyException.class,
                () -> loader.loadDictionary(file.toString()));
    }
}
