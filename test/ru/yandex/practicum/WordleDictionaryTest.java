package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WordleDictionaryTest {

    private static PrintWriter log;

    @BeforeAll
    static void initLog() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void normalizeWordTrimsLowercaseAndReplacesYo() {
        assertEquals("гонец", WordleDictionary.normalizeWord("  ГоНеЦ  "));
        assertEquals("прием", WordleDictionary.normalizeWord("ПриЁМ"));
        assertEquals("елка ель", WordleDictionary.normalizeWord("Ёлка Ель"));
        assertEquals("", WordleDictionary.normalizeWord("   "));
        assertEquals("", WordleDictionary.normalizeWord(null));
    }

    @Test
    void isGameWordChecksLengthAndAlphabet() {
        assertTrue(WordleDictionary.isGameWord("гонец"));
        assertTrue(WordleDictionary.isGameWord("прием"));
        assertFalse(WordleDictionary.isGameWord("ежик"));
        assertFalse(WordleDictionary.isGameWord("кот"));
        assertFalse(WordleDictionary.isGameWord("домики"));
        assertFalse(WordleDictionary.isGameWord("привет"));
        assertFalse(WordleDictionary.isGameWord("12345"));
        assertFalse(WordleDictionary.isGameWord("прив!"));
        assertFalse(WordleDictionary.isGameWord("privet"));
        assertFalse(WordleDictionary.isGameWord("прив т"));
        assertFalse(WordleDictionary.isGameWord(null));
    }

    @Test
    void dictionaryFiltersGameWordsFromRawLines() throws WordleProgramException {
        WordleDictionary dictionary = new WordleDictionary(
                Arrays.asList("Гонец", "Приём", "домик", "абракадабра", "", "   "), log);
        assertEquals(4, dictionary.size());
        assertEquals(3, dictionary.gameWordsSize());
        assertTrue(dictionary.getGameWords().containsAll(Arrays.asList("гонец", "прием", "домик")));
        assertFalse(dictionary.getGameWords().contains("абракадабра"));
    }

    @Test
    void containsWordNormalizesInput() throws WordleProgramException {
        WordleDictionary dictionary = new WordleDictionary(
                Arrays.asList("Гонец", "Приём", "домик"), log);
        assertTrue(dictionary.containsWord("гонец"));
        assertTrue(dictionary.containsWord("  ГОНЕЦ "));
        assertTrue(dictionary.containsWord("приём"));
        assertTrue(dictionary.containsGameWord("прием"));
        assertFalse(dictionary.containsWord("кто"));
    }

    @Test
    void emptyRawWordsThrowException() {
        assertThrows(WordleDictionaryEmptyException.class,
                () -> new WordleDictionary(Collections.emptyList(), log));
        assertThrows(WordleDictionaryEmptyException.class,
                () -> new WordleDictionary(null, log));
    }

    @Test
    void dictionaryWithoutGameWordsThrowsException() {
        assertThrows(WordleDictionaryEmptyException.class,
                () -> new WordleDictionary(Arrays.asList("кот", "абракадабра"), log));
    }

    @Test
    void getRandomWordReturnsGameWord() throws WordleProgramException {
        WordleDictionary dictionary = new WordleDictionary(
                Arrays.asList("гонец", "прием", "домик"), log);
        for (int i = 0; i < 100; i++) {
            String word = dictionary.getRandomWord();
            assertTrue(dictionary.containsGameWord(word));
            assertEquals(WordleDictionary.WORD_LENGTH, word.length());
        }
    }

    @Test
    void compareWordsMarksHitsPresentsAndMisses() {
        assertEquals("+^-^-", WordleDictionary.compareWords("гонец", "герой"));
        assertEquals("+++++", WordleDictionary.compareWords("герой", "герой"));
        assertEquals("-----", WordleDictionary.compareWords("ххххх", "герой"));
        assertEquals("+--+-", WordleDictionary.compareWords("ааааа", "абваб"));
        assertEquals("-++--", WordleDictionary.compareWords("ббббб", "аббат"));
        assertEquals("^^^^-", WordleDictionary.compareWords("абаба", "бабаб"));
        assertEquals("+++--", WordleDictionary.compareWords("ффффф", "фффйй"));
    }

    @Test
    void compareWordsRequiresSameLength() {
        assertThrows(IllegalArgumentException.class,
                () -> WordleDictionary.compareWords("кот", "гонец"));
        assertThrows(IllegalArgumentException.class,
                () -> WordleDictionary.compareWords(null, "гонец"));
    }

    @Test
    void gameWordsListIsUnmodifiable() throws WordleProgramException {
        WordleDictionary dictionary = new WordleDictionary(
                Arrays.asList("гонец", "прием", "домик"), log);
        List<String> gameWords = dictionary.getGameWords();
        assertThrows(UnsupportedOperationException.class, () -> gameWords.add("взлом"));
    }
}
