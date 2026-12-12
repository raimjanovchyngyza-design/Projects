import java.util.Scanner;

public class Battleship {

    static Scanner sc = new Scanner(System.in);

    static int[] sizes = {1, 2, 4};
    static String[] names = {"1-cell ship", "2-cell ship", "4-cell ship"};

    static char[][] playerBoard = new char[10][10];
    static char[][] computerBoard = new char[10][10];
    static int[][] playerIds = new int[10][10];
    static int[][] computerIds = new int[10][10];
    static int[] playerHits = new int[3];
    static int[] computerHits = new int[3];

    static int readNumber(String text) {
        System.out.print(text);
        if (sc.hasNextInt()) {
            return sc.nextInt();
        }
        sc.next();
        return -1;
    }

    static boolean isValid(int r, int c) {
        return r >= 0 && r <= 9 && c >= 0 && c <= 9;
    }

    static void fillWater(char[][] board, int[][] ids) {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                board[i][j] = '~';
                ids[i][j] = -1;
            }
        }
    }

    static void printLegend() {
        System.out.println("Legend: ~ water | S your ship | X hit | o miss (also cells around a sunk ship)");
    }


    static void printBoard(char[][] board, boolean hide) {
        System.out.println("   0 1 2 3 4 5 6 7 8 9");
        for (int i = 0; i < 10; i++) {
            System.out.print(i + "  ");
            for (int j = 0; j < 10; j++) {
                char cell = board[i][j];
                if (hide && cell == 'S') {
                    cell = '~';
                }
                System.out.print(cell + " ");
            }
            System.out.println();
        }
    }

    static int tryPlace(char[][] board, int[][] ids, int ship, int r, int c, boolean horizontal) {
        int size = sizes[ship];
        for (int i = 0; i < size; i++) {
            int rr = r;
            int cc = c;
            if (horizontal) {
                cc = c + i;
            } else {
                rr = r + i;
            }
            if (!isValid(rr, cc)) {
                return 1;
            }
            if (board[rr][cc] == 'S') {
                return 2;
            }
        }
        for (int i = 0; i < size; i++) {
            int rr = r;
            int cc = c;
            if (horizontal) {
                cc = c + i;
            } else {
                rr = r + i;
            }
            board[rr][cc] = 'S';
            ids[rr][cc] = ship;
        }
        return 0;
    }

    static void placePlayerShips() {
        for (int ship = 0; ship < 3; ship++) {
            boolean placed = false;
            while (!placed) {
                System.out.println();
                System.out.println("Place your " + names[ship] + ":");
                int r = readNumber("Row (0-9): ");
                int c = readNumber("Column (0-9): ");
                boolean horizontal = true;
                if (sizes[ship] > 1) {
                    System.out.print("Direction (H - to the right, V - down): ");
                    String d = sc.next().toUpperCase();
                    if (d.equals("H")) {
                        horizontal = true;
                    } else if (d.equals("V")) {
                        horizontal = false;
                    } else {
                        System.out.println("Invalid direction! Enter H or V.");
                        continue;
                    }
                }
                if (!isValid(r, c)) {
                    System.out.println("Invalid coordinates!");
                    continue;
                }
                int result = tryPlace(playerBoard, playerIds, ship, r, c, horizontal);
                if (result == 1) {
                    System.out.println("The ship does not fit on the board! Try another place.");
                } else if (result == 2) {
                    System.out.println("Ships overlap! Try another place.");
                } else {
                    placed = true;
                    printBoard(playerBoard, false);
                }
            }
        }
    }

    static void placeComputerShips() {
        for (int ship = 0; ship < 3; ship++) {
            boolean placed = false;
            while (!placed) {
                int r = (int) (Math.random() * 10);
                int c = (int) (Math.random() * 10);
                boolean horizontal = Math.random() < 0.5;
                if (tryPlace(computerBoard, computerIds, ship, r, c, horizontal) == 0) {
                    placed = true;
                }
            }
        }
    }

    static void markAround(char[][] board, int[][] ids, int ship) {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (ids[i][j] == ship) {
                    for (int dr = -1; dr <= 1; dr++) {
                        for (int dc = -1; dc <= 1; dc++) {
                            int nr = i + dr;
                            int nc = j + dc;
                            if (isValid(nr, nc) && board[nr][nc] == '~') {
                                board[nr][nc] = 'o';
                            }
                        }
                    }
                }
            }
        }
    }


    static int shoot(char[][] board, int[][] ids, int[] hits, int r, int c) {
        if (board[r][c] == 'S') {
            board[r][c] = 'X';
            int ship = ids[r][c];
            hits[ship]++;
            if (hits[ship] == sizes[ship]) {
                markAround(board, ids, ship);
                return 2;
            }
            return 1;
        }
        board[r][c] = 'o';
        return 0;
    }

    static void printResult(int result) {
        if (result == 0) {
            System.out.println("Miss.");
        } else if (result == 1) {
            System.out.println("Hit!");
        } else {
            System.out.println("Hit! Ship sunk! Cells around it are marked.");
        }
    }

    public static void main(String[] args) {
        fillWater(playerBoard, playerIds);
        fillWater(computerBoard, computerIds);

        System.out.println("___ BATTLESHIP______");
        printLegend();
        System.out.println("You have 3 ships: 1-cell, 2-cell and 4-cell.");
        placePlayerShips();
        placeComputerShips();

        int playerShipsLeft = 3;
        int computerShipsLeft = 3;
        int playerShots = 0;
        int computerShots = 0;

        while (playerShipsLeft > 0 && computerShipsLeft > 0) {
            System.out.println();
            printLegend();
            System.out.println("Computer board:");
            printBoard(computerBoard, true);
            System.out.println("Your board:");
            printBoard(playerBoard, false);

            boolean done = false;
            while (!done) {
                int r = readNumber("Your shot: row (0-9): ");
                int c = readNumber("Your shot: column (0-9): ");
                if (!isValid(r, c)) {
                    System.out.println("Invalid coordinates!");
                } else if (computerBoard[r][c] == 'X' || computerBoard[r][c] == 'o') {
                    System.out.println("This cell is already shot or marked!");
                } else {
                    playerShots++;
                    int result = shoot(computerBoard, computerIds, computerHits, r, c);
                    printResult(result);
                    if (result == 2) {
                        computerShipsLeft--;
                    }
                    done = true;
                }
            }

            if (computerShipsLeft == 0) {
                break;
            }

            int cr;
            int cc;
            do {
                cr = (int) (Math.random() * 10);
                cc = (int) (Math.random() * 10);
            } while (playerBoard[cr][cc] == 'X' || playerBoard[cr][cc] == 'o');

            computerShots++;
            System.out.println("Computer shot: row " + cr + ", column " + cc);
            int result = shoot(playerBoard, playerIds, playerHits, cr, cc);
            printResult(result);
            if (result == 2) {
                playerShipsLeft--;
            }
        }

        System.out.println();
        System.out.println("Computer board:");
        printBoard(computerBoard, false);
        System.out.println("Your board:");
        printBoard(playerBoard, false);
        if (computerShipsLeft == 0) {
            System.out.println("You win!");
        } else {
            System.out.println("Computer wins!");
        }
        System.out.println("Your valid shots: " + playerShots);
        System.out.println("Computer valid shots: " + computerShots);
    }
}