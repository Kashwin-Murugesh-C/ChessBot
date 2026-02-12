import java.util.*;

public class Main {
    static char[][] board = new char[8][8];
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        initializeBoard();

        while (true) {
            printBoard();

            // --- Player's Turn ---
            playerMove();
            if (!isKingAlive('k')) {
                printBoard();
                System.out.println("🎉 You captured the bot's King. You Win!");
                break;
            }

            // --- Bot's Turn ---
            System.out.println("🤖 Bot is thinking...");
            int[] bestMove = Bot.findBestMove(board);
            
            if (bestMove != null) {
                executeMove(bestMove);
            } else {
                System.out.println("Checkmate or Stalemate!");
                break;
            }

            if (!isKingAlive('K')) {
                printBoard();
                System.out.println("🤖 Bot captured your King. Bot Wins!");
                break;
            }
        }
    }

    static void initializeBoard() {
        String white = "RNBQKBNR";
        String black = "rnbqkbnr";
        for (int i = 0; i < 8; i++) {
            board[0][i] = black.charAt(i);
            board[1][i] = 'p';
            board[6][i] = 'P';
            board[7][i] = white.charAt(i);
        }
        for (int i = 2; i < 6; i++) Arrays.fill(board[i], '.');
    }

    static void printBoard() {
        System.out.println("\n   a b c d e f g h");
        for (int i = 0; i < 8; i++) {
            System.out.print((8 - i) + "  ");
            for (int j = 0; j < 8; j++) {
                System.out.print(board[i][j] + " ");
            }
            System.out.println(" " + (8 - i));
        }
        System.out.println("   a b c d e f g h\n");
    }

    static void playerMove() {
        System.out.print("Your move (e2 e4): ");
        String from = sc.next();
        String to = sc.next();

        int fr = 8 - (from.charAt(1) - '0');
        int fc = from.charAt(0) - 'a';
        int tr = 8 - (to.charAt(1) - '0');
        int tc = to.charAt(0) - 'a';

        if (fr < 0 || fr > 7 || fc < 0 || fc > 7) {
            System.out.println("Invalid Input!");
            return;
        }

        board[tr][tc] = board[fr][fc];
        board[fr][fc] = '.';
    }

    static void executeMove(int[] m) {
        char fromCol = (char) ('a' + m[1]);
        int fromRow = 8 - m[0];
        char toCol = (char) ('a' + m[3]);
        int toRow = 8 - m[2];

        System.out.println("Bot moved: " + fromCol + fromRow + " -> " + toCol + toRow);
        board[m[2]][m[3]] = board[m[0]][m[1]];
        board[m[0]][m[1]] = '.';
    }

    static boolean isKingAlive(char king) {
        for (char[] row : board)
            for (char c : row)
                if (c == king) return true;
        return false;
    }
}