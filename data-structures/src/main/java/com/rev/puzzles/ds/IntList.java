package com.rev.puzzles.ds;

public final class IntList {

    private int end = 0;
    private final int[] ints;

    public IntList(final int size) {
        this.ints = new int[size];
    }

    public void add(final int add) {
        ints[end++] = add;
    }

    public int pop() {
        return ints[end--];
    }

    public int size() {
        return end;
    }

    public void clear() {
        end = 0;
    }

    public int get(final int i) {
        return ints[i];
    }

    public void addAll(final int[] list) {
        System.arraycopy(list, 0, ints, end, list.length);
        end += list.length;
    }

    public boolean isEmpty() {
        return end == 0;
    }
}
