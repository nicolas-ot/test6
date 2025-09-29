package org.example;

public class Util {
    public static <T> void swap(T[] a, int x, int y) {
        T temp = a[x];
        a[x] = a[y];
        a[y] = temp;
    }

    public static <T> void swap(int[] a, int x, int y) {
        int temp = a[x];
        a[x] = a[y];
        a[y] = temp;
    }

    public static void swap(final char[] a, final int x, final int y) {
        char temp = a[x];
        a[x] = a[y];
        a[y] = temp;
    }
}
