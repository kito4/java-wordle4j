package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WordleGameTest {

    private static final List<String> SMALL_DICTIONARY = Arrays.asList(
            "миска", "маска", "мышка", "кот", "собака");

    private static final List<String> BIG_DICTIONARY = Arrays.asList(
            "герой", "гонец", "слово", "принц", "слеза", "пурга", "капот", "туман",
            "филин", "шляпа", "мышка", "ложка", "миска", "зебра", "вилка", "сапог",
            "печка", "ручка", "маска", "лампа", "книга", "буква", "цифра", "точка",
            "музей", "театр", "экран", "камин", "дверь", "крыша", "труба");

    private static PrintWriter log;

    private WordleDictionary smallDictionary;
    private WordleDictionary bigDictionary;

    @BeforeAll
    static void initLog() {
        log = new PrintWriter(System.out, true);
    }

    @BeforeEach
    void initDictionaries() throws WordleProgramException {
        smallDictionary = new WordleDictionary(SMALL_DICTIONARY, log);
        bigDictionary = new WordleDictionary(BIG_DICTIONARY, log);
    }

    private String wordOtherThan(WordleGame game, String... excluded) {
        for (String word : bigDictionary.getGameWords()) {
            if (!word.equals(game.getAnswer()) && !Arrays.asList(excluded).contains(word)) {
                return word;
            }
        }
        throw new IllegalStateException("В словаре не нашлось неверного слова");
    }

    @Test
    void gameStartsWithSixStepsAndRandomAnswer() {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(1));
        assertFalse(game.isOver());
        assertEquals(WordleGame.TOTAL_STEPS, game.getSteps());
        assertNotNull(game.getAnswer());
        assertTrue(bigDictionary.containsGameWord(game.getAnswer()));
    }

    @Test
    void takeGuessDecrementsStepsAndRecordsHistory() throws WordleGameException {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(2));
        String wrongWord = wordOtherThan(game);
        String hint = game.takeGuess(wrongWord);

        assertEquals(WordleGame.TOTAL_STEPS - 1, game.getSteps());
        assertEquals(1, game.getHistory().size());
        assertEquals(wrongWord, game.getHistory().get(0).getWord());
        assertEquals(hint, game.getHistory().get(0).getHint());
        assertEquals(WordleDictionary.WORD_LENGTH, hint.length());
        assertFalse(game.isOver());
    }

    @Test
    void guessingAnswerWinsTheGame() throws WordleGameException {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(3));
        String hint = game.takeGuess(game.getAnswer());

        assertTrue(game.isWin());
        assertTrue(game.isOver());
        assertFalse(game.isLost());
        assertEquals("+++++", hint);
        assertEquals(WordleGame.TOTAL_STEPS - 1, game.getSteps());
    }

    @Test
    void runningOutOfStepsLosesTheGame() throws WordleGameException {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(4));
        String wrongWord = wordOtherThan(game);
        for (int i = 0; i < WordleGame.TOTAL_STEPS; i++) {
            game.takeGuess(wrongWord);
        }
        assertTrue(game.isLost());
        assertTrue(game.isOver());
        assertFalse(game.isWin());
        assertEquals(0, game.getSteps());
        assertEquals(WordleGame.TOTAL_STEPS, game.getHistory().size());
        String finalWrong = wordOtherThan(game);
        assertThrows(IllegalStateException.class, () -> game.takeGuess(finalWrong));
        assertThrows(IllegalStateException.class, () -> game.getHint());
    }

    @Test
    void unknownWordDoesNotConsumeStep() {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(5));
        assertThrows(WordNotFoundInDictionary.class, () -> game.takeGuess("фывап"));
        assertEquals(WordleGame.TOTAL_STEPS, game.getSteps());
        assertEquals(0, game.getHistory().size());
    }

    @Test
    void malformedWordsDoNotConsumeStep() {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(6));
        String[] malformed = {"кот", "привет", "12345", "прив!", "privet", "прив т", ""};
        for (String word : malformed) {
            assertThrows(WordFormatException.class, () -> game.takeGuess(word),
                    "ожидалась ошибка формата для слова: " + word);
        }
        assertThrows(WordFormatException.class, () -> game.takeGuess(null));
        assertEquals(WordleGame.TOTAL_STEPS, game.getSteps());
        assertEquals(0, game.getHistory().size());
    }

    @Test
    void hintsDoNotRepeat() {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(7));
        Set<String> hints = new HashSet<>();
        int hintCount = 15;
        for (int i = 0; i < hintCount; i++) {
            String hint = game.getHint();
            assertTrue(bigDictionary.containsGameWord(hint));
            hints.add(hint);
        }
        assertEquals(hintCount, hints.size());
    }

    @Test
    void hintStaysConsistentWithAllPreviousGuesses() throws WordleGameException {
        WordleGame game = new WordleGame(bigDictionary, log, new Random(8));
        game.takeGuess(wordOtherThan(game));
        game.takeGuess(wordOtherThan(game, game.getHistory().get(0).getWord()));
        String hint = game.getHint();
        for (WordleGame.Attempt attempt : game.getHistory()) {
            assertEquals(attempt.getHint(),
                    WordleDictionary.compareWords(attempt.getWord(), hint),
                    "подсказка " + hint + " противоречит ходу " + attempt.getWord());
        }
    }

    @Test
    void computerPlaysAloneOnSmallDictionaryAndAlwaysWins() throws WordleGameException {
        for (long seed = 1; seed <= 100; seed++) {
            WordleGame autoGame = new WordleGame(smallDictionary, log, new Random(seed));
            Set<String> guessed = new HashSet<>();
            while (!autoGame.isOver()) {
                String hint = autoGame.getHint();
                assertTrue(guessed.add(hint), "подсказка повторилась: " + hint);
                autoGame.takeGuess(hint);
                assertTrue(autoGame.getCandidateCount() >= 1);
            }
            assertTrue(autoGame.isWin(), "компьютер не угадал при seed=" + seed);
            assertTrue(autoGame.getHistory().size() <= WordleGame.TOTAL_STEPS);
        }
    }

    @Test
    void computerPlaysAloneOnBigDictionaryAndWinsMostGames() throws WordleGameException {
        int games = 50;
        int wins = 0;
        for (long seed = 1; seed <= games; seed++) {
            WordleGame autoGame = new WordleGame(bigDictionary, log, new Random(seed));
            while (!autoGame.isOver()) {
                autoGame.takeGuess(autoGame.getHint());
                assertTrue(autoGame.getCandidateCount() >= 1);
            }
            if (autoGame.isWin()) {
                wins++;
            }
        }
        assertTrue(wins >= games * 8 / 10,
                "компьютер угадал слишком редко: " + wins + " из " + games);
    }
}
