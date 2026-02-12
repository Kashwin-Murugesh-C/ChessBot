import java.util.*;

public class Bot {
    static final int DEPTH = 3;

    public static int[] findBestMove(char[][] board) {
        List<int[]> moves = generateLegalMoves(board, true);
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int[] m : moves) {
            char target = board[m[2]][m[3]];
            board[m[2]][m[3]] = board[m[0]][m[1]];
            board[m[0]][m[1]] = '.';

            int score = minimax(board, DEPTH - 1, false, Integer.MIN_VALUE, Integer.MAX_VALUE);

            board[m[0]][m[1]] = board[m[2]][m[3]];
            board[m[2]][m[3]] = target;

            if (score > bestScore) {
                bestScore = score;
                bestMove = m;
            }
        }
        return bestMove;
    }

    static int minimax(char[][] b, int depth, boolean isMax, int alpha, int beta) {
        if (depth == 0) return evaluate(b);

        List<int[]> moves = generateLegalMoves(b, isMax);
        if (moves.isEmpty()) return isMax ? -9999 : 9999;

        int extreme = isMax ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int[] m : moves) {
            char target = b[m[2]][m[3]];
            b[m[2]][m[3]] = b[m[0]][m[1]];
            b[m[0]][m[1]] = '.';

            int score = minimax(b, depth - 1, !isMax, alpha, beta);

            b[m[0]][m[1]] = b[m[2]][m[3]];
            b[m[2]][m[3]] = target;

            if (isMax) {
                extreme = Math.max(extreme, score);
                alpha = Math.max(alpha, score);
            } else {
                extreme = Math.min(extreme, score);
                beta = Math.min(beta, score);
            }
            if (beta <= alpha) break;
        }
        return extreme;
    }

    static int evaluate(char[][] b) {
        int score = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                int val = switch (Character.toLowerCase(b[r][c])) {
                    case 'p' -> 10; case 'n', 'b' -> 30;
                    case 'r' -> 50; case 'q' -> 90;
                    case 'k' -> 900; default -> 0;
                };
                score += Character.isLowerCase(b[r][c]) ? val : -val;
            }
        }
        return score;
    }

    static List<int[]> generateLegalMoves(char[][] b, boolean isBot) {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (b[r][c] != '.' && Character.isLowerCase(b[r][c]) == isBot) {
                    for (int tr = 0; tr < 8; tr++) {
                        for (int tc = 0; tc < 8; tc++) {
                            if (isValid(b[r][c], r, c, tr, tc, b)) {
                                moves.add(new int[]{r, c, tr, tc});
                            }
                        }
                    }
                }
            }
        }
        return moves;
    }

    static boolean isValid(char p, int fr, int fc, int tr, int tc, char[][] b) {
        if (fr == tr && fc == tc) return false;
        boolean isBot = Character.isLowerCase(p);
        if (b[tr][tc] != '.' && Character.isLowerCase(b[tr][tc]) == isBot) return false;

        int dr = Math.abs(tr - fr);
        int dc = Math.abs(tc - fc);

        switch (Character.toLowerCase(p)) {
            case 'p' -> {
                int dir = isBot ? 1 : -1;
                if (fc == tc && b[tr][tc] == '.') {
                    if (tr - fr == dir) return true;
                    if (tr - fr == 2 * dir && (isBot ? fr == 1 : fr == 6)) return b[fr + dir][fc] == '.';
                }
                return (dc == 1 && tr - fr == dir && b[tr][tc] != '.');
            }
            case 'r' -> { return (fr == tr || fc == tc) && isPathClear(fr, fc, tr, tc, b); }
            case 'n' -> { return (dr == 2 && dc == 1) || (dr == 1 && dc == 2); }
            case 'b' -> { return (dr == dc) && isPathClear(fr, fc, tr, tc, b); }
            case 'q' -> { return (dr == dc || fr == tr || fc == tc) && isPathClear(fr, fc, tr, tc, b); }
            case 'k' -> { return dr <= 1 && dc <= 1; }
            default -> { return false; }
        }
    }

    static boolean isPathClear(int fr, int fc, int tr, int tc, char[][] b) {
        int rStep = Integer.compare(tr, fr);
        int cStep = Integer.compare(tc, fc);
        int r = fr + rStep, c = fc + cStep;
        while (r != tr || c != tc) {
            if (b[r][c] != '.') return false;
            r += rStep; c += cStep;
        }
        return true;
    }
}