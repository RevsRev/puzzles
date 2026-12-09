package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;

public final class D09 {

    public static final int[] BOUNDS = new int[] {
            -1, 0,
            0, 1,
            1, 0,
            0, -1};

    private static final Map<Character, Long> PRINT_TIMES = printTimes();

    @AocProblemI(year = 2026, day = 9, part = 1, solved = "7987168531")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final char[][] board = LoaderUtils.linesToCharMatrix(resourceLoader.resources());

        fillBoardDeterministically(board, new ArrayList<>());
        return computeScore(board);
    }

    @AocProblemI(year = 2026, day = 9, part = 2, solved = "8759582636")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final char[][] board = LoaderUtils.linesToCharMatrix(resourceLoader.resources());

        fillBoardDeterministically(board, new ArrayList<>());

        final int hashCount = getPointsForChar(board, '#').size();
        final int loopLength = board.length * board[0].length - hashCount;

        final Set<Point> unresolved = new HashSet<>(getPointsForChar(board, '.'));

        final boolean foundLoopNewWay = fillBoardDeterministicallyWithOneLoop(unresolved, board, loopLength);

        if (!foundLoopNewWay) {
            throw new RuntimeException("Couldn't find a loop!");
        }

        return computeScore(board);
    }

    private boolean fillBoardDeterministicallyWithOneLoop(
            final Set<Point> unresolved,
            final char[][] board,
            final int loopLength) {

        final Point point = unresolved.stream().min((p1, p2) -> viableSymbols(board, p1.x, p1.y).size() - viableSymbols(board, p2.x, p2.y).size()).get();
        final List<Character> characters = viableSymbols(board, point.x, point.y);
        for (int i = 0; i < characters.size(); i++) {
            final List<Point> capture = new ArrayList<>();
            unresolved.remove(point);
            capture.add(point);
            try {
                board[point.x][point.y] = characters.get(i);
                fillBoardDeterministically(board, capture, point);
                capture.forEach(unresolved::remove);
            } catch (Exception e) {
                unwindCapture(board, capture);
                unresolved.addAll(capture);
                continue;
            }

            final Optional<Integer> maybeLoop = findAnyLoop(board, capture);
            if (maybeLoop.isPresent()) {
                final int foundLength = maybeLoop.get();
                if (foundLength != loopLength) {
                    unwindCapture(board, capture);
                    unresolved.addAll(capture);
                }
                else {
                    return true;
                }
            } else {
                if (fillBoardDeterministicallyWithOneLoop(unresolved, board, loopLength)) {
                    return true;
                }
                else {
                    unwindCapture(board, capture);
                    unresolved.addAll(capture);
                }
            }
        }
        unresolved.add(point);
        return false;
    }

    private boolean equalArrays(final char[][] board, final char[][] knownCorrectSolution) {
        for (int i = 0; i < board.length; i++) {
            if (!Arrays.equals(board[i], knownCorrectSolution[i])) {
                return false;
            }
        }
        return true;
    }

    private Optional<Integer> findAnyLoop(final char[][] board, final List<Point> startingPoints) {
        for (final Point startingPoint : startingPoints) {
            final Optional<Integer> maybeLoop = traverseLoop(board, startingPoint.x, startingPoint.y);
            if (maybeLoop.isPresent()) {
                return maybeLoop;
            }
        }
        return Optional.empty();
    }

    private void unwindCapture(final char[][] board, final List<Point> capture) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (capture.contains(new Point(i, j))) {
                    board[i][j] = '.';
                }
            }
        }
    }

    private Optional<Integer> traverseLoop(char[][] board, int i, int j) {
        final Point p = new Point(i, j);
        List<Point> neighbours = getNeighbours(board, i, j);
        final Point forwards = neighbours.get(0);
        final Point backwards = neighbours.get(1);

        final Deque<Point> queue = new ArrayDeque();
        queue.add(p);

        Point previous = p;
        Point current = forwards;
        while (symbolDetermined(board, current.x, current.y) && (queue.size() == 1 || !queue.peekLast().equals(queue.peekFirst()))) {
            queue.add(current);
            final Point finalPrevious = new Point(previous.x, previous.y);
            Point next = getNeighbours(board, current.x, current.y).stream()
                    .filter(point -> !point.equals(finalPrevious)).findAny().orElseThrow();
            previous = current;
            current = next;
        }

        previous = p;
        current = backwards;
        while (symbolDetermined(board, current.x, current.y) && (queue.size() == 1 || !queue.peekLast().equals(queue.peekFirst()))) {
            queue.add(current);
            final Point finalPrevious = new Point(previous.x, previous.y);
            Point next = getNeighbours(board, current.x, current.y).stream()
                    .filter(point -> !point.equals(finalPrevious)).findAny().orElseThrow();
            previous = current;
            current = next;
        }

        if (queue.size() > 1 && queue.peekFirst().equals(queue.peekLast())) {
            return Optional.of(queue.size() - 1);
        }
        return Optional.empty();
    }

    private boolean findLoop(final char[][] board, final int loopLength) {
        final Point p = findStart(board);
        final Stack<Point> loop = new Stack<>();
        loop.add(p);

        return findLoop(board, loopLength, null, p, loop);
    }

    private boolean findLoop(final char[][] board, final int loopLength, final Point previous, final Point current, final Stack<Point> loop) {
//        System.out.println("Depth: " + loop.size() + " target: " + loopLength);
        if (loop.size() == loopLength) {
            return true;
        }

        if (current.x < 0 || current.x >= board.length || current.y >= board[0].length) {
            return false;
        }

        if (symbolDetermined(board, current.x, current.y)) {
            List<Point> neighbours = getNeighbours(board, current.x, current.y);
            final Point nextPoint = neighbours.stream().filter(n -> !n.equals(previous)).findFirst().orElseThrow();
            if (loop.contains(nextPoint)) {
                return false;
            }
            loop.push(nextPoint);
            if (findLoop(board, loopLength, current, nextPoint, loop)) {
                return true;
            } else {
                loop.pop();
            }
        } else {
            List<Character> characters = viableSymbols(board, current.x, current.y);
            for (int i = 0; i < characters.size(); i++) {
                board[current.x][current.y] = characters.get(i);
                List<Point> neighbours = getNeighbours(board, current.x, current.y);
                final Point nextPoint =
                        neighbours.stream().filter(n -> !n.equals(previous)).findFirst().orElseThrow();
                if (loop.contains(nextPoint)) {
                    board[current.x][current.y] = '.';
                    continue;
                }
                loop.push(nextPoint);
                if (findLoop(board, loopLength, current, nextPoint, loop)) {
                    return true;
                } else {
                    board[current.x][current.y] = '.';
                    loop.pop();
                }
            }
        }
        return false;
    }

    private List<Point> getNeighbours(char[][] board, int i, int j) {
        final char symbol = board[i][j];
        if (symbol == '.' || symbol == '#') {
            throw new RuntimeException("Can't get neighbours for unresolved symbol %s".formatted(symbol));
        }

        return switch (symbol) {
            case '-' -> List.of(new Point(i, j - 1), new Point(i, j + 1));
            case '|' -> List.of(new Point(i - 1, j), new Point(i + 1, j));
            case 'J' -> List.of(new Point(i - 1, j), new Point(i, j - 1));
            case 'L' -> List.of(new Point(i - 1, j), new Point(i, j + 1));
            case '7' -> List.of(new Point(i + 1, j), new Point(i, j - 1));
            case 'F' -> List.of(new Point(i + 1, j), new Point(i, j + 1));
            default -> throw new RuntimeException("Can't get neighbours for unknown symbol %s".formatted(symbol));
        };
    }

    private Point findStart(final char[][] board) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] != '.' && board[i][j] != '#') {
                    return new Point(i, j);
                }
            }
        }
        throw new RuntimeException("Cannot find start point!");
    }

    private List<Point> getPointsForChar(final char[][] board, final char counting) {
        final List<Point> points = new ArrayList<>();
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] == counting) {
                    points.add(new Point(i, j));
                }
            }
        }
        return points;
    }

    private void fillBoardDeterministically(char[][] board, final List<Point> capture) {
        boolean workToDo = true;
        while (workToDo) {
            workToDo = false;
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[0].length; j++) {
                    if (symbolDetermined(board, i, j)) {
                        continue;
                    }
                    List<Character> viableSymbols = viableSymbols(board, i, j);
                    if (viableSymbols.size() == 1) {
                        final char deducedSymbol = viableSymbols.getFirst();
                        if (deducedSymbol != '%') {
                            workToDo = true;
                            capture.add(new Point(i, j));
                            board[i][j] = deducedSymbol;
                        }
                    }
                }
            }
        }
    }

    private void fillBoardDeterministically(char[][] board, final List<Point> capture, final Point seed) {
        final Stack<Point> check = new Stack<>();
        check.addAll(neighbourPoints(board, seed).stream().filter(pt -> !symbolDetermined(board, pt)).toList());
        while (!check.isEmpty()) {
            final Point pop = check.pop();
            if (symbolDetermined(board, pop.x, pop.y)) {
                continue;
            }
            final List<Character> characters = viableSymbols(board, pop.x, pop.y);
            if (characters.size() == 1) {
                board[pop.x][pop.y] = characters.getFirst();
                capture.add(pop);
                check.addAll(neighbourPoints(board, pop).stream().filter(pt -> !symbolDetermined(board, pt)).toList());
            }
        }
    }

    private static List<Point> neighbourPoints(final char[][] board, final Point point) {
        final List<Point> retval = new ArrayList<>();
        if (point.x > 0) {
            retval.add(new Point(point.x - 1, point.y));
        }
        if (point.x < board.length - 1) {
            retval.add(new Point(point.x + 1, point.y));
        }

        if (point.y > 0) {
            retval.add(new Point(point.x, point.y - 1));
        }
        if (point.y < board[0].length - 1) {
            retval.add(new Point(point.x, point.y + 1));
        }
        return retval;
    }

    private static boolean symbolDetermined(final char[][] board, final Point point) {
        return symbolDetermined(board, point.x, point.y);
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

    private List<Character> viableSymbols(final char[][] board, final int i, final int j) {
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
            throw new RuntimeException("Cannot determine this tile uniquely: (%s,%s)".formatted(i, j));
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

    private record Point(int x, int y) {
    }
}
