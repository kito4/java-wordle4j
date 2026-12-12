package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class WordleDictionary {

    public static final int WORD_LENGTH = 5;

    // строчные буквы 'а'..'я' идут подряд в Unicode, буква ё заменена на е
    public static final char FIRST_LETTER = 'а';
    public static final int ALPHABET_SIZE = 'я' - 'а' + 1;

    public static final char LETTER_MISSED = '-';
    public static final char LETTER_HIT = '+';
    public static final char LETTER_PRESENT = '^';

    private final List<String> words;
    private final List<String> gameWords;

    public WordleDictionary(List<String> rawWords, PrintWriter log) throws WordleProgramException {
        Set<String> uniqueWords = new LinkedHashSet<>();
        if (rawWords != null) {
            for (String raw : rawWords) {
                String normalized = normalizeWord(raw);
                if (!normalized.isEmpty()) {
                    uniqueWords.add(normalized);
                }
            }
        }
        this.words = new ArrayList<>(uniqueWords);

        this.gameWords = new ArrayList<>();
        for (String word : words) {
            if (isGameWord(word)) {
                gameWords.add(word);
            }
        }

        if (words.isEmpty()) {
            throw new WordleDictionaryEmptyException("Словарь пуст: в файле не найдено ни одного слова");
        }
        if (gameWords.isEmpty()) {
            throw new WordleDictionaryEmptyException("Словарь пуст: ни одно слово не состоит из "
                    + WORD_LENGTH + " русских букв");
        }
        log.println("[WordleDictionary] Словарь создан: всего слов " + words.size()
                + ", игровых слов " + gameWords.size());
    }

    public static String normalizeWord(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public static boolean isGameWord(String normalizedWord) {
        if (normalizedWord == null || normalizedWord.length() != WORD_LENGTH) {
            return false;
        }
        for (int i = 0; i < normalizedWord.length(); i++) {
            if (!isRussianLetter(normalizedWord.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isRussianLetter(char c) {
        return c >= FIRST_LETTER && c <= 'я';
    }

    public static String compareWords(String guess, String answer) {
        if (guess == null || answer == null || guess.length() != answer.length()) {
            throw new IllegalArgumentException("Слова разной длины или не заданы: "
                    + guess + " / " + answer);
        }
        StringBuilder hint = new StringBuilder(answer.length());
        hint.setLength(answer.length());

        // сколько раз каждая буква ответа ещё не найдена — учёт повторяющихся букв
        int[] letterCounts = new int[ALPHABET_SIZE];

        // первый проход: буквы на своих местах
        for (int i = 0; i < answer.length(); i++) {
            char answerChar = answer.charAt(i);
            if (guess.charAt(i) == answerChar) {
                hint.setCharAt(i, LETTER_HIT);
            } else {
                hint.setCharAt(i, LETTER_MISSED);
                letterCounts[letterIndex(answerChar)]++;
            }
        }

        // второй проход: буквы не на своих местах или отсутствующие
        for (int i = 0; i < guess.length(); i++) {
            if (hint.charAt(i) == LETTER_HIT) {
                continue;
            }
            int letterIndex = letterIndex(guess.charAt(i));
            if (letterCounts[letterIndex] > 0) {
                hint.setCharAt(i, LETTER_PRESENT);
                letterCounts[letterIndex]--;
            } else {
                hint.setCharAt(i, LETTER_MISSED);
            }
        }
        return hint.toString();
    }

    private static int letterIndex(char letter) {
        return letter - FIRST_LETTER;
    }

    public boolean containsWord(String word) {
        return words.contains(normalizeWord(word));
    }

    public boolean containsGameWord(String normalizedWord) {
        return gameWords.contains(normalizedWord);
    }

    public String getRandomWord() {
        return getRandomWord(new Random());
    }

    public String getRandomWord(Random random) {
        if (gameWords.isEmpty()) {
            throw new WordleStateException("Нельзя выбрать случайное слово: словарь игровых слов пуст");
        }
        return gameWords.get(random.nextInt(gameWords.size()));
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    public List<String> getGameWords() {
        return Collections.unmodifiableList(gameWords);
    }

    public int size() {
        return words.size();
    }

    public int gameWordsSize() {
        return gameWords.size();
    }
}
