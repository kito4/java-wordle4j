package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WordleTest {

    private static final List<String> SINGLE_WORD_DICTIONARY = Arrays.asList(
            "принц", "кот", "собака", "абракадабра");

    private static PrintWriter log;

    private String lastOutput;

    @BeforeAll
    static void initLog() {
        log = new PrintWriter(System.out, true);
    }

    private WordleGame playGame(List<String> rawWords, String input, Random random)
            throws WordleProgramException {
        WordleDictionary dictionary = new WordleDictionary(rawWords, log);
        InputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        WordleGame game = Wordle.run(in, out, dictionary, log, random);
        lastOutput = buffer.toString(StandardCharsets.UTF_8);
        return game;
    }

    @Test
    void playerWinsByTypingTheAnswer() throws Exception {
        WordleGame game = playGame(SINGLE_WORD_DICTIONARY, "принц\n", new Random(11));

        assertTrue(game.isWin());
        assertEquals(WordleGame.TOTAL_STEPS - 1, game.getSteps());
        assertTrue(lastOutput.contains("+++++"));
        assertTrue(lastOutput.contains("Победа!"));
        assertTrue(lastOutput.contains("# загаданное слово: принц"));
    }

    @Test
    void invalidInputDoesNotConsumeAttempts() throws Exception {
        WordleGame game = playGame(SINGLE_WORD_DICTIONARY, "кот\nфывап\n12345\nпринц\n", new Random(12));

        assertTrue(game.isWin());
        assertEquals(WordleGame.TOTAL_STEPS - 1, game.getSteps());
        assertTrue(lastOutput.contains("Попытка не потрачена"));
        assertTrue(lastOutput.contains("нет в словаре"));
        assertTrue(lastOutput.contains("+++++"));
    }

    @Test
    void emptyInputRequestsHintWithoutSpendingAttempts() throws Exception {
        List<String> rawWords = Arrays.asList("миска", "маска", "мышка", "кот", "собака");
        WordleGame game = playGame(rawWords, "\n\n\n\n\n\n\n", new Random(13));

        assertFalse(game.isWin());
        assertFalse(game.isLost());
        assertEquals(WordleGame.TOTAL_STEPS, game.getSteps());
        for (String word : Arrays.asList("миска", "маска", "мышка")) {
            assertTrue(lastOutput.contains(word), "в выводе нет подсказки " + word);
        }
        assertTrue(lastOutput.contains("# загаданное слово: "));
    }

    @Test
    void runningOutOfStepsLosesTheGame() throws Exception {
        List<String> rawWords = Arrays.asList(
                "герой", "гонец", "слово", "принц", "слеза", "пурга", "капот");
        long seed = 42;
        WordleGame probe = playGame(rawWords, "", new Random(seed));
        String answer = probe.getAnswer();

        StringBuilder input = new StringBuilder();
        int typedGuesses = 0;
        for (String word : rawWords) {
            if (!word.equals(answer) && typedGuesses < WordleGame.TOTAL_STEPS) {
                input.append(word).append('\n');
                typedGuesses++;
            }
        }
        assertEquals(WordleGame.TOTAL_STEPS, typedGuesses);

        WordleGame game = playGame(rawWords, input.toString(), new Random(seed));
        assertTrue(game.isLost());
        assertEquals(0, game.getSteps());
        assertTrue(lastOutput.contains("Увы, попытки закончились."));
        assertTrue(lastOutput.contains("# загаданное слово: " + answer));
    }

    @Test
    void immediateEndOfInputFinishesGameGracefully() throws Exception {
        WordleGame game = playGame(SINGLE_WORD_DICTIONARY, "", new Random(14));

        assertFalse(game.isWin());
        assertFalse(game.isLost());
        assertTrue(lastOutput.contains("# загаданное слово: принц"));
        assertFalse(lastOutput.contains("Победа!"));
        assertFalse(lastOutput.contains("Увы"));
    }
}
