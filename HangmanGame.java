import java.util.*;
import java.io.*;
import java.nio.file.*;

public class HangmanGame {
    private static final String[] DEFAULT_WORDS = {
            "programming", "adventure", "mystery",
            "experiment", "guitar", "space", "journey"
    };
    private static final int MAX_ATTEMPTS = 7;
    private static final String STATS_FILE = "hangman_stats.txt";

    private String secretWord;
    private char[] currentState;
    private int attemptsLeft;
    private Set<Character> usedLetters;
    private boolean gameOver;
    private boolean won;
    private int hintsLeft;

    // Statistics
    private static int totalGames = 0;
    private static int wins = 0;
    private static int losses = 0;

    public HangmanGame(List<String> wordList) {
        Random random = new Random();
        this.secretWord = wordList.get(random.nextInt(wordList.size()));
        this.currentState = new char[secretWord.length()];
        Arrays.fill(currentState, '_');
        this.attemptsLeft = MAX_ATTEMPTS;
        this.usedLetters = new HashSet<>();
        this.gameOver = false;
        this.won = false;
        this.hintsLeft = 1;
    }

    public void play() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Hangman Game!");
        System.out.println("You have " + attemptsLeft + " attempts to guess the word.");
        System.out.println("Type 'hint' for a hint");

        while (!gameOver) {
            displayGameState();
            System.out.print("Enter a letter: ");
            String input = scanner.nextLine().toLowerCase();

            if (input.equals("hint")) {
                useHint();
                continue;
            }

            if (!isValidInput(input)) {
                System.out.println("Invalid input! Enter one letter or 'hint' for hint.");
                continue;
            }

            char letter = input.charAt(0);
            processLetter(letter);
            checkGameEnd();
        }

        displayResult();
        updateStatistics();
    }

    private boolean isValidInput(String input) {
        return input.length() == 1 && Character.isLetter(input.charAt(0));
    }

    private void processLetter(char letter) {
        if (usedLetters.contains(letter)) {
            System.out.println("You already used this letter!");
            return;
        }

        usedLetters.add(letter);
        boolean found = false;

        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == letter) {
                currentState[i] = letter;
                found = true;
            }
        }

        if (found) {
            System.out.println("Correct! Letter '" + letter + "' is in the word.");
        } else {
            attemptsLeft--;
            System.out.println("Wrong! Letter '" + letter + "' is not in the word.");
            System.out.println("Attempts left: " + attemptsLeft);
        }
    }

    private void useHint() {
        if (hintsLeft > 0) {
            for (int i = 0; i < secretWord.length(); i++) {
                if (currentState[i] == '_') {
                    currentState[i] = secretWord.charAt(i);
                    hintsLeft--;
                    attemptsLeft--; // Penalty for hint
                    System.out.println("Hint used! Revealed letter: " + secretWord.charAt(i));
                    System.out.println("Hints left: " + hintsLeft);
                    System.out.println("Attempts left: " + attemptsLeft);
                    return;
                }
            }
        } else {
            System.out.println("No hints left!");
        }
    }

    private void checkGameEnd() {
        // Check win
        boolean allGuessed = true;
        for (char c : currentState) {
            if (c == '_') {
                allGuessed = false;
                break;
            }
        }

        if (allGuessed) {
            gameOver = true;
            won = true;
            return;
        }

        // Check loss
        if (attemptsLeft <= 0) {
            gameOver = true;
            won = false;
        }
    }

    private void displayGameState() {
        System.out.println("\nCurrent word: " + String.valueOf(currentState));
        System.out.println("Used letters: " + usedLetters);
        System.out.println("Attempts left: " + attemptsLeft);
        if (hintsLeft > 0) {
            System.out.println("Hints left: " + hintsLeft);
        }
        drawHangman();
    }

    private void drawHangman() {
        String[] stages = new String[8];
        stages[0] = "     \n     \n     \n     \n     \n";
        stages[1] = "  |  \n  |  \n  |  \n  |  \n  |  \n";
        stages[2] = "  ______\n  |\n  |\n  |\n  |\n  |\n";
        stages[3] = "  ______\n  |    |\n  |\n  |\n  |\n  |\n";
        stages[4] = "  ______\n  |    |\n  |    O\n  |\n  |\n  |\n";
        stages[5] = "  ______\n  |    |\n  |    O\n  |    |\n  |\n  |\n";
        stages[6] = "  ______\n  |    |\n  |    O\n  |   /|\\\n  |\n  |\n";
        stages[7] = "  ______\n  |    |\n  |    O\n  |   /|\\\n  |   / \\\n  |\n";

        int stage = MAX_ATTEMPTS - attemptsLeft;
        // Ensure stage is within bounds
        if (stage < 0) stage = 0;
        if (stage >= stages.length) stage = stages.length - 1;

        System.out.println(stages[stage]);
    }

    private void displayResult() {
        if (won) {
            System.out.println("\nCongratulations! You won!");
            System.out.println("The word was: " + secretWord);
        } else {
            System.out.println("\nGame over! You lost.");
            System.out.println("The word was: " + secretWord);
        }
    }

    private void updateStatistics() {
        totalGames++;
        if (won) wins++; else losses++;
        saveStatistics();
    }

    private static void loadStatistics() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(STATS_FILE));
            if (lines.size() >= 3) {
                totalGames = Integer.parseInt(lines.get(0));
                wins = Integer.parseInt(lines.get(1));
                losses = Integer.parseInt(lines.get(2));
            }
        } catch (IOException e) {
            // File doesn't exist, use defaults
        }
    }

    private static void saveStatistics() {
        try (PrintWriter writer = new PrintWriter(STATS_FILE)) {
            writer.println(totalGames);
            writer.println(wins);
            writer.println(losses);
        } catch (IOException e) {
            System.out.println("Error saving statistics: " + e.getMessage());
        }
    }

    private static void displayStatistics() {
        System.out.println("\n=== STATISTICS ===");
        System.out.println("Total games: " + totalGames);
        System.out.println("Wins: " + wins);
        System.out.println("Losses: " + losses);
        if (totalGames > 0) {
            double winRate = (double) wins / totalGames * 100;
            System.out.printf("Win rate: %.1f%%\n", winRate);
        }
    }

    private static List<String> loadWordsFromFile(String filename) {
        List<String> words = new ArrayList<>();
        try {
            words = Files.readAllLines(Paths.get(filename));
            words.removeIf(String::isEmpty);
        } catch (IOException e) {
            System.out.println("Could not load words from file. Using default words.");
            words.addAll(Arrays.asList(DEFAULT_WORDS));
        }
        return words;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        loadStatistics();

        List<String> wordList = Arrays.asList(DEFAULT_WORDS);

        // Load words from file if specified
        if (args.length > 0) {
            wordList = loadWordsFromFile(args[0]);
        }

        boolean playAgain = true;

        while (playAgain) {
            System.out.println("\n=== NEW GAME ===");

            // Difficulty selection
            System.out.println("Choose difficulty level:");
            System.out.println("1 - Easy (10 attempts)");
            System.out.println("2 - Medium (7 attempts)");
            System.out.println("3 - Hard (5 attempts)");
            System.out.print("Your choice: ");

            int difficulty = 2; // default medium
            try {
                difficulty = scanner.nextInt();
            } catch (InputMismatchException e) {
                // Keep default value
            }
            scanner.nextLine(); // consume newline

            HangmanGame game = new HangmanGame(wordList);
            switch (difficulty) {
                case 1:
                    game.attemptsLeft = 10;
                    game.hintsLeft = 2; // More hints for easy mode
                    break;
                case 3:
                    game.attemptsLeft = 5;
                    game.hintsLeft = 0; // No hints for hard mode
                    break;
                default:
                    game.attemptsLeft = 7;
                    game.hintsLeft = 1;
                    break;
            }

            game.play();
            displayStatistics();

            System.out.print("\nPlay again? (yes/no): ");
            String response = scanner.nextLine().toLowerCase();
            playAgain = response.equals("yes") || response.equals("y");
        }

        System.out.println("Thanks for playing! Goodbye!");
        scanner.close();
    }
}