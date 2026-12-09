package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class D09 {

    public static final int[] BOUNDS = new int[]{
            -1, 0,
            0, 1,
            1, 0,
            0, -1};

    private static final Map<Character, Long> PRINT_TIMES = printTimes();

    @AocProblemI(year = 2026, day = 9, part = 1)
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final char[][] board = LoaderUtils.linesToCharMatrix(resourceLoader.resources());

        fillBoardDeterministically(board);
        return computeScore(board);
    }

    @AocProblemI(year = 2026, day = 9, part = 2)
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        return 0L;
    }

    private void fillBoardDeterministically(char[][] board) {
        boolean workToDo = true;
        while (workToDo) {
            workToDo = false;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[0].length; j++) {
                    if (symbolDetermined(board, i, j)) {
                        continue;
                    }
                    List<Character> viableSymbols = deduceSymbol(board, i, j);
                    if (viableSymbols.size() == 1) {
                        final char deducedSymbol = viableSymbols.getFirst();
                        if (deducedSymbol != '%') {
                            workToDo = true;
                            board[i][j] = deducedSymbol;
                        }
                    }
                }
            }
        }
    }

    private static boolean symbolDetermined(char[][] board, int i, int j) {
        if (PRINT_TIMES.containsKey(board[i][j])) {
            return true;
        }

        if (board[i][j] == '#') {
            return true;
        }
        return false;
    }

    private List<Character> deduceSymbol(final char[][] board, final int i, final int j) {
        final List<Integer> viableDirections = new ArrayList<>();
        final List<Integer> determinedDirections = new ArrayList<>();
        for (int k = 0; k < BOUNDS.length / 2; k++) {
            final int delI = BOUNDS[2 * k];
            final int delJ = BOUNDS[2 * k + 1];
            final int checkI = i + delI;
            final int checkJ = j + delJ;


            if (checkI < 0 || checkI >= board.length || checkJ < 0 || checkJ >= board[0].length) {
                continue;
            }

            char tile = board[checkI][checkJ];
            if (tile == '.') {
                viableDirections.add(k);
                continue;
            }

            if (tile == '#') {
                continue;
            }

            if (k == 0) { //above
                if (tile == '|' || tile == 'F' || tile == '7') {
                    determinedDirections.add(k);
                }
                continue;
            }

            if (k == 1) { //right
                if (tile == '-' || tile == '7' || tile == 'J') {
                    determinedDirections.add(k);
                }
                continue;
            }

            if (k == 2) { //below
                if (tile == '|' || tile == 'J' || tile == 'L') {
                    determinedDirections.add(k);
                }
                continue;
            }

            if (k == 3) { //left
                if (tile == '-' || tile == 'L' || tile == 'F') {
                    determinedDirections.add(k);
                }
                continue;
            }
        }

        if (determinedDirections.size() > 2) {
            throw new RuntimeException("Cannot determine this tile uniquely: (%s,%s)".formatted(i,j));
        }

        if (determinedDirections.size() == 2) {
            int firstDir = determinedDirections.stream().min(Integer::compare).get();
            int secondDir = determinedDirections.stream().max(Integer::compare).get();

            return List.of(computeCharacterFromDirectionIndexes(firstDir, secondDir));
        }

        if (determinedDirections.size() == 1) {
            final List<Character> feasible = new ArrayList<>();
            final int determinedDirection = determinedDirections.getFirst();
            for (Integer viableDirection : viableDirections) {
                if (viableDirection != determinedDirection) {
                    feasible.add(computeCharacterFromDirectionIndexes(determinedDirection, viableDirection));
                }
            }
            return feasible;
        }

        final List<Character> feasible = new ArrayList<>();
        for (int k = 0; k < viableDirections.size(); k++) {
            for (int l = k + 1; l < viableDirections.size(); l++) {
                feasible.add(computeCharacterFromDirectionIndexes(viableDirections.get(k), viableDirections.get(l)));
            }
        }
        return feasible;
    }

    private static char computeCharacterFromDirectionIndexes(final int firstDir, final int secondDir) {
        if (firstDir > secondDir) {
            return computeCharacterFromDirectionIndexes(secondDir, firstDir);
        }

        if (firstDir == 0) {
            if (secondDir == 1) {
                return 'L';
            } else if (secondDir == 2) {
                return '|';
            } else if (secondDir == 3) {
                return 'J';
            }
        } else if (firstDir == 1) {
            if (secondDir == 2) {
                return 'F';
            } else if (secondDir == 3) {
                return '-';
            }
        } else if (firstDir == 2) {
            if (secondDir == 3) {
                return '7';
            }
        }
        throw new RuntimeException("Should be impossible?");
    }

    private static long computeScore(char[][] board) {
        long score = 0;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] != '.' && board[i][j] != '#') {
                    score += (1 + i + 1000L * j) * PRINT_TIMES.get(board[i][j]);
                }
            }
        }
        return score;
    }

    private static Map<Character, Long> printTimes() {
        final Map<Character, Long> printTimes = new HashMap<>();
        printTimes.put('|', 2L);
        printTimes.put('-', 3L);
        printTimes.put('F', 5L);
        printTimes.put('7', 7L);
        printTimes.put('L', 11L);
        printTimes.put('J', 13L);
        return printTimes;
    }
}
