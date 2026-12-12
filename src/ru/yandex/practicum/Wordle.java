package ru.yandex.practicum;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

public class Wordle {

    public static final String DEFAULT_DICTIONARY_FILE = "words_ru.txt";
    public static final String LOG_FILE = "wordle.log";

    public static void main(String[] args) {
        String dictionaryFile = args.length > 0 ? args[0] : DEFAULT_DICTIONARY_FILE;
        try {
            try (PrintWriter log = createLogWriter()) {
                try {
                    runGame(dictionaryFile, log);
                } catch (Exception e) {
                    log.println("[Wordle] Работа программы прервана ошибкой: " + e);
                    e.printStackTrace(log);
                    System.out.println("Произошла ошибка, подробности в файле " + LOG_FILE);
                }
            }
        } catch (WordleLogException e) {
            System.out.println("Не удалось создать лог-файл " + LOG_FILE + ": " + e.getMessage());
        }
    }

    private static void runGame(String dictionaryFile, PrintWriter log) throws WordleProgramException {
        log.println("[Wordle] Запуск игры, файл словаря: " + dictionaryFile);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.loadDictionary(dictionaryFile);
        run(System.in, System.out, dictionary, log);
    }

    public static WordleGame run(InputStream in, PrintStream out,
                                 WordleDictionary dictionary, PrintWriter log) {
        return run(in, out, dictionary, log, new Random());
    }

    public static WordleGame run(InputStream in, PrintStream out, WordleDictionary dictionary,
                                 PrintWriter log, Random random) {
        WordleGame game = new WordleGame(dictionary, log, random);
        out.println("Компьютер загадал слово из " + WordleDictionary.WORD_LENGTH + " букв."
                + " У вас " + WordleGame.TOTAL_STEPS + " попыток.");
        out.println("Введите слово и нажмите Enter. Пустой ввод — получить подсказку.");

        Scanner scanner = new Scanner(in);
        while (!game.isOver() && scanner.hasNextLine()) {
            out.print("> ");
            out.flush();
            String word = WordleDictionary.normalizeWord(scanner.nextLine());

            if (word.isEmpty()) {
                out.println(game.getHint());
                continue;
            }
            try {
                String hint = game.takeGuess(word);
                out.println(hint);
            } catch (WordleGameException e) {
                out.println(e.getMessage() + " Попытка не потрачена.");
                continue;
            }

            if (game.isWin()) {
                int attempts = WordleGame.TOTAL_STEPS - game.getSteps();
                out.println("Победа! Вы угадали слово за " + attempts + " "
                        + pluralAttempts(attempts) + ".");
            } else if (game.isLost()) {
                out.println("Увы, попытки закончились.");
            }
        }
        log.println("[Wordle] Игра завершена: ответ " + game.getAnswer()
                + ", победа " + game.isWin() + ", осталось попыток " + game.getSteps());
        out.println("# загаданное слово: " + game.getAnswer());
        return game;
    }

    private static PrintWriter createLogWriter() throws WordleLogException {
        try {
            return new PrintWriter(new BufferedWriter(
                    new FileWriter(LOG_FILE, StandardCharsets.UTF_8)), true);
        } catch (IOException e) {
            throw new WordleLogException("Не удалось создать файл лога " + LOG_FILE, e);
        }
    }

    private static String pluralAttempts(int attempts) {
        if (attempts % 10 == 1 && attempts % 100 != 11) {
            return "попытку";
        }
        return "попытки";
    }
}
