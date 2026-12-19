package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.ds.FasterChars;
import com.rev.puzzles.ds.IntList;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

import static com.rev.puzzles.ds.FasterChars.DIRECTIONS;
import static com.rev.puzzles.ds.FasterChars.DOWN;
import static com.rev.puzzles.ds.FasterChars.LEFT;
import static com.rev.puzzles.ds.FasterChars.RIGHT;
import static com.rev.puzzles.ds.FasterChars.UP;

public final class D09 {

    private static final Map<Character, Long> PRINT_TIMES = printTimes();

    private final int[] neighbours = new int[2];
    private final IntList viableDirections = new IntList(4);
    private final IntList determinedDirections = new IntList(4);
    private IntList check;

    @AocProblemI(year = 2026, day = 9, part = 1, solved = "7987168531")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final FasterChars board = FasterChars.create(LoaderUtils.linesToCharMatrix(resourceLoader.resources()));
        check = new IntList(board.size());

        fillBoardDeterministically(board);
        return computeScore(board);
    }

    @AocProblemI(year = 2026, day = 9, part = 2, solved = "8759582636")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final FasterChars board = FasterChars.create(LoaderUtils.linesToCharMatrix(resourceLoader.resources()));
        check = new IntList(board.size());

        fillBoardDeterministically(board);

        final int hashCount = board.findChars('#').length;
        final int loopLength = board.size() - hashCount;

        final List<Integer> list = Arrays.stream(board.findChars('.')).sorted().boxed().toList();
        final Comparator<Integer> comparator =
                Comparator.<Integer>comparingInt(i -> viableSymbols(board, i).size())
                        .thenComparingInt(i -> i);
        final Queue<Integer> unresolved = new PriorityQueue<>(comparator);
        unresolved.addAll(list);

        final boolean foundLoop = fillBoardDeterministicallyWithOneLoop(unresolved, board, loopLength);

        if (!foundLoop) {
            throw new RuntimeException("Couldn't find a loop!");
        }

        return computeScore(board);
    }

    private boolean fillBoardDeterministicallyWithOneLoop(
            final Queue<Integer> unresolved,
            final FasterChars board,
            final int loopLength) {

        final Integer point = unresolved.remove();
        final List<Character> characters = viableSymbols(board, point);
        for (int i = 0; i < characters.size(); i++) {
            final List<Integer> capture = new ArrayList<>();
            capture.add(point);

            board.set(point, characters.get(i));
            fillBoardDeterministically(board, capture, unresolved, point);

            final int maybeLoop = findAnyLoop(board, capture);
            if (maybeLoop != -1) {
                if (maybeLoop != loopLength) {
                    unwindCapture(board, capture, unresolved);
                } else {
                    return true;
                }
            } else {
                capture.forEach(unresolved::remove);
                if (fillBoardDeterministicallyWithOneLoop(unresolved, board, loopLength)) {
                    return true;
                } else {
                    unwindCapture(board, capture, unresolved);
                }
            }
        }
        unresolved.add(point);
        return false;
    }

    private int findAnyLoop(final FasterChars board, final List<Integer> startingPoints) {
        for (final Integer startingPoint : startingPoints) {
            final int maybeLoop = traverseLoop(board, startingPoint);
            if (maybeLoop != -1) {
                return maybeLoop;
            }
        }
        return -1;
    }

    private void unwindCapture(final FasterChars board, final List<Integer> capture, final Queue<Integer> unresolved) {
        for (final int index : capture) {
            board.set(index, '.');
            unresolved.add(index);
        }
    }

    private int traverseLoop(final FasterChars board, final int start) {
        computeNeighbours(board, start);
        final int forwards = neighbours[0];

        int len = 1;
        int previous = start;
        int current = forwards;
        while (symbolDetermined(board, current) && (len == 1 || current != start)) {
            len++;
            computeNeighbours(board, current);
            final int next = neighbours[0] != previous ? neighbours[0] : neighbours[1];
            previous = current;
            current = next;
        }

        if (current == start && len > 1) {
            return len;
        }
        return -1;
    }

    private void computeNeighbours(final FasterChars board, final int index) {
        final char symbol = board.charAt(index);
        if (symbol == '.' || symbol == '#') {
            throw new RuntimeException("Can't get neighbours for unresolved symbol %s".formatted(symbol));
        }

        switch (symbol) {
            case '-' -> {
                neighbours[0] = board.getNeighbour(index, LEFT);
                neighbours[1] = board.getNeighbour(index, RIGHT);
            }
            case '|' -> {
                neighbours[0] = board.getNeighbour(index, UP);
                neighbours[1] = board.getNeighbour(index, DOWN);
            }
            case 'J' -> {
                neighbours[0] = board.getNeighbour(index, LEFT);
                neighbours[1] = board.getNeighbour(index, UP);
            }
            case 'L' -> {
                neighbours[0] = board.getNeighbour(index, RIGHT);
                neighbours[1] = board.getNeighbour(index, UP);
            }
            case '7' -> {
                neighbours[0] = board.getNeighbour(index, LEFT);
                neighbours[1] = board.getNeighbour(index, DOWN);
            }
            case 'F' -> {
                neighbours[0] = board.getNeighbour(index, DOWN);
                neighbours[1] = board.getNeighbour(index, RIGHT);
            }
            default -> throw new RuntimeException("Can't get neighbours for unknown symbol %s".formatted(symbol));
        }
    }

    private void fillBoardDeterministically(final FasterChars board) {
        long work;
        do {
            work = board.iterate(
                    (b, index) -> {
                        if (!symbolDetermined(b, index)) {
                            final List<Character> viableSymbols = viableSymbols(b, index);
                            if (viableSymbols.size() == 1) {
                                b.set(index, viableSymbols.getFirst());
                                return 1L;
                            }
                        }
                        return 0L;
                    });
        }
        while (work != 0);
    }

    private void fillBoardDeterministically(
            final FasterChars board,
            final List<Integer> capture,
            final Queue<Integer> unresolved,
            final Integer seed) {
        check.clear();
        check.addAll(neighbourPoints(board, seed));
        while (!check.isEmpty()) {
            final int pop = check.pop();
            if (symbolDetermined(board, pop)) {
                continue;
            }
            final List<Character> characters = viableSymbols(board, pop);
            if (characters.size() == 1) {
                board.set(pop, characters.getFirst());
                capture.add(pop);
                unresolved.remove(pop);
                check.addAll(neighbourPoints(board, pop));
            }
        }
    }

    private static int[] neighbourPoints(final FasterChars board, final int point) {
        return Arrays.stream(DIRECTIONS).map(dir -> board.getNeighbour(point, dir)).filter(n -> n != -1).toArray();
    }

    private static boolean symbolDetermined(final FasterChars board, final int index) {
        final char c = board.charAt(index);
        return c == '|' || c == '-' || c == 'F' || c == '7' || c == 'L' || c == 'J' || c == '#';

    }

    private List<Character> viableSymbols(final FasterChars board, final int index) {
        viableDirections.clear();
        determinedDirections.clear();

        for (final int dir : DIRECTIONS) {
            final int neighbour = board.getNeighbour(index, dir);
            if (neighbour == -1) {
                continue;
            }

            final char c = board.charAt(neighbour);
            if (c == '#') {
                continue;
            }

            if (c == '.') {
                viableDirections.add(dir);
                continue;
            }

            switch (dir) {
                case UP -> {
                    if (c == '|' || c == 'F' || c == '7') {
                        determinedDirections.add(dir);
                    }
                }
                case RIGHT -> {
                    if (c == '-' || c == '7' || c == 'J') {
                        determinedDirections.add(dir);
                    }
                }
                case DOWN -> {
                    if (c == '|' || c == 'J' || c == 'L') {
                        determinedDirections.add(dir);
                    }
                }
                case LEFT -> {
                    if (c == '-' || c == 'L' || c == 'F') {
                        determinedDirections.add(dir);
                    }
                }
                default -> throw new IllegalArgumentException();
            }
        }

        if (determinedDirections.size() > 2) {
            return List.of();
        }

        if (determinedDirections.size() == 2) {
            final int firstDir = determinedDirections.get(0);
            final int secondDir = determinedDirections.get(1);

            return List.of(computeCharacterFromDirectionIndexes(firstDir, secondDir));
        }

        if (determinedDirections.size() == 1) {
            final List<Character> feasible = new ArrayList<>();
            final int determinedDirection = determinedDirections.get(0);
            for (int i = 0; i < viableDirections.size(); i++) {
                final int viableDirection = viableDirections.get(i);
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
        return switch (firstDir) {
            case UP -> switch (secondDir) {
                case RIGHT -> 'L';
                case DOWN -> '|';
                case LEFT -> 'J';
                default -> throw new IllegalArgumentException();
            };
            case RIGHT -> switch (secondDir) {
                case UP -> 'L';
                case DOWN -> 'F';
                case LEFT -> '-';
                default -> throw new IllegalArgumentException();
            };
            case DOWN -> switch (secondDir) {
                case UP -> '|';
                case RIGHT -> 'F';
                case LEFT -> '7';
                default -> throw new IllegalArgumentException();
            };
            case LEFT -> switch (secondDir) {
                case UP -> 'J';
                case RIGHT -> '-';
                case DOWN -> '7';
                default -> throw new IllegalArgumentException();
            };
            default -> throw new IllegalArgumentException();
        };
    }

    private static long computeScore(final FasterChars board) {
        return board.iterate((b, index) -> {
            final char c = b.charAt(index);
            if (c != '.' && c != '#') {
                return (1 + b.row(index) + 1000L * b.column(index)) * PRINT_TIMES.get(c);
            }
            return 0L;
        });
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
