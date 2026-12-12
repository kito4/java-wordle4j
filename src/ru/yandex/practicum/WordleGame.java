package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WordleGame {

    public static final int TOTAL_STEPS = 6;

    private final String answer;
    private int steps;
    private final WordleDictionary dictionary;
    private final List<Attempt> history = new ArrayList<>();
    private final Set<String> usedWords = new HashSet<>();
    private final Random random;
    private final PrintWriter log;

    // кэш слов, согласованных со всеми предыдущими ходами
    private List<String> candidates;
    private boolean candidatesDirty = true;
    private boolean win;

    public static final class Attempt {

        private final String word;
        private final String hint;

        public Attempt(String word, String hint) {
            this.word = word;
            this.hint = hint;
        }

        public String getWord() {
            return word;
        }

        public String getHint() {
            return hint;
        }
    }

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, log, new Random());
    }

    public WordleGame(WordleDictionary dictionary, PrintWriter log, Random random) {
        this.dictionary = dictionary;
        this.log = log;
        this.random = random;
        this.answer = dictionary.getRandomWord(random);
        this.steps = TOTAL_STEPS;
        log.println("[WordleGame] Новая игра: загадано слово из "
                + WordleDictionary.WORD_LENGTH + " букв, попыток " + steps);
    }

    public String takeGuess(String word) throws WordleGameException {
        if (isOver()) {
            throw new IllegalStateException("Игра уже завершена, ход невозможен");
        }
        if (word == null) {
            throw new WordFormatException("Слово не задано");
        }
        if (word.length() != WordleDictionary.WORD_LENGTH
                || !WordleDictionary.isGameWord(word)) {
            throw new WordFormatException("Слово должно состоять из "
                    + WordleDictionary.WORD_LENGTH + " русских букв");
        }
        if (!dictionary.containsGameWord(word)) {
            throw new WordNotFoundInDictionary("Слова «" + word + "» нет в словаре");
        }
        if (steps <= 0) {
            throw new WordleStateException("Попытки исчерпаны, но игра не завершена");
        }

        steps--;
        String hint = WordleDictionary.compareWords(word, answer);
        history.add(new Attempt(word, hint));
        usedWords.add(word);
        candidatesDirty = true;

        if (word.equals(answer)) {
            win = true;
        }
        log.println("[WordleGame] Ход: слово " + word + ", подсказка " + hint
                + ", осталось попыток " + steps + ", вариантов " + getCandidates().size());
        return hint;
    }

    public String getHint() {
        if (isOver()) {
            throw new IllegalStateException("Игра уже завершена, подсказка невозможна");
        }
        List<String> actualCandidates = getCandidates();

        List<String> pool = new ArrayList<>(actualCandidates.size());
        for (String candidate : actualCandidates) {
            if (!usedWords.contains(candidate)) {
                pool.add(candidate);
            }
        }

        String hint;
        if (!pool.isEmpty()) {
            hint = pool.get(random.nextInt(pool.size()));
            usedWords.add(hint);
        } else {
            // вырожденный случай: все согласованные слова уже показывались
            hint = actualCandidates.get(random.nextInt(actualCandidates.size()));
            log.println("[WordleGame] Внимание: пул подсказок исчерпан, слово " + hint + " повторяется");
        }
        log.println("[WordleGame] Подсказка: " + hint + " (согласованных вариантов "
                + actualCandidates.size() + ")");
        return hint;
    }

    private List<String> getCandidates() {
        if (!candidatesDirty) {
            return candidates;
        }
        List<String> recalculated = new ArrayList<>();
        boolean answerFound = false;
        for (String word : dictionary.getGameWords()) {
            // слово согласовано, если подсказка к нему как к ответу совпадает с полученной
            boolean consistent = true;
            for (Attempt attempt : history) {
                if (!WordleDictionary.compareWords(attempt.getWord(), word).equals(attempt.getHint())) {
                    consistent = false;
                    break;
                }
            }
            if (consistent) {
                recalculated.add(word);
                answerFound |= word.equals(answer);
            }
        }
        if (!answerFound) {
            throw new WordleStateException("Потеряно загаданное слово при пересчёте вариантов");
        }
        candidates = recalculated;
        candidatesDirty = false;
        return candidates;
    }

    public int getCandidateCount() {
        return getCandidates().size();
    }

    public boolean isWin() {
        return win;
    }

    public boolean isLost() {
        return !win && steps == 0;
    }

    public boolean isOver() {
        return win || steps == 0;
    }

    public int getSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public List<Attempt> getHistory() {
        return history;
    }
}
