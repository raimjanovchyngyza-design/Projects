import java.util.Scanner;

public class Wordy {

    static String[][] words = {
            {"JAVA", "LOOP", "CODE"},          // уровень 1: 4 буквы
            {"ARRAY", "SCORE", "WHILE"},       // уровень 2: 5 букв
            {"STRING", "METHOD", "RETURN"}     // уровень 3: 6 букв
    };

    static int readChoice(Scanner sc, String text, int min, int max) {
        while (true) {
            System.out.print(text);
            if (sc.hasNextInt()) {
                int n = sc.nextInt();
                if (n >= min && n <= max) {
                    return n;
                }
            } else {
                sc.next();
            }
            System.out.println("Invalid choice! Enter a number from " + min + " to " + max + ".");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== WHEEL OF FORTUNE ===");

        while (true) {
            System.out.println();
            System.out.println("Choose difficulty:");
            System.out.println("1) 4 letters");
            System.out.println("2) 5 letters");
            System.out.println("3) 6 letters");
            System.out.println("0) Exit");
            int level = readChoice(sc, "Your choice: ", 0, 3);
            if (level == 0) {
                System.out.println("Goodbye!");
                break;
            }

            int variant = readChoice(sc, "Choose word variant (1-3): ", 1, 3);
            String word = words[level - 1][variant - 1];

            playGame(sc, word);
        }
    }

    static void playGame(Scanner sc, String word) {
        boolean[] opened = new boolean[word.length()];
        String used = "";
        int attempts = 6;
        int score = 0;

        while (attempts > 0 && !allOpened(opened)) {
            System.out.println();
            printWord(word, opened);
            System.out.println("Attempts left: " + attempts + " | Score: " + score);
            System.out.print("Guess (A-Z): ");
            String input = sc.next().toUpperCase();


            if (input.length() != 1 || input.charAt(0) < 'A' || input.charAt(0) > 'Z') {
                System.out.println("Invalid input! Enter one letter A-Z.");
                continue;
            }
            char letter = input.charAt(0);


            if (used.indexOf(letter) >= 0) {
                System.out.println("You already used this letter!");
                continue;
            }
            used = used + letter;

            int count = 0;
            for (int i = 0; i < word.length(); i++) {
                if (word.charAt(i) == letter && !opened[i]) {
                    opened[i] = true;
                    count++;
                }
            }

            if (count > 0) {
                score = score + count * 10;
                System.out.println("Correct! +" + (count * 10) + " points");
            } else {
                attempts--;
                System.out.println("Wrong letter!");
            }
        }

        System.out.println();
        if (allOpened(opened)) {
            System.out.println("You win!");
        } else {
            System.out.println("You lose!");
        }
        System.out.println("Word: " + word);
        System.out.println("Score: " + score);
    }

    static boolean allOpened(boolean[] opened) {
        for (int i = 0; i < opened.length; i++) {
            if (!opened[i]) {
                return false;
            }
        }
        return true;
    }

    static void printWord(String word, boolean[] opened) {
        System.out.print("Word: ");
        for (int i = 0; i < word.length(); i++) {
            if (opened[i]) {
                System.out.print(word.charAt(i) + " ");
            } else {
                System.out.print("_ ");
            }
        }
        System.out.println();
    }
}