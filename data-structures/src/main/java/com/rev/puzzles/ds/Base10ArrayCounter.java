package com.rev.puzzles.ds;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class Base10ArrayCounter {

    private final byte[] arr = new byte[64];
    private int start = arr.length - 1;
    private int count = 0;

    public Base10ArrayCounter() {
        Arrays.fill(arr, (byte) '0');
    }

    public void increment() {
        count++;
        int col = arr.length - 1;
        do {
            if (arr[col] == '9') {
                arr[col] = '0';
                col--;
            } else {
                arr[col]++;
                break;
            }
        } while (true);

        if (col < start) {
            start = col;
        }
    }

    public int count() {
        return count;
    }

    public void copyInto(final byte[] dest, final int begin) {
        System.arraycopy(arr, this.start, dest, begin, arr.length - this.start);
    }

    public int numDigits() {
        return arr.length - start;
    }

    public byte[] getArr() {
        return arr;
    }

    @Override
    public String toString() {
        return new String(arr, start, arr.length - start, StandardCharsets.US_ASCII);
    }
}
