package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Rand {
    public static final Random RNG = new Random();
    private Rand() {}
    /** Random int from a to b inclusive. */
    public static int R(int a, int b) { return a + RNG.nextInt(b - a + 1); }
    public static double rnd() { return RNG.nextDouble(); }
    public static boolean chance(double p) { return RNG.nextDouble() < p; }
    public static int pickI(int... a) { return a[RNG.nextInt(a.length)]; }
    public static double pickD(double... a) { return a[RNG.nextInt(a.length)]; }
    @SafeVarargs public static <T> T pick(T... a) { return a[RNG.nextInt(a.length)]; }
    public static <T> T pick(List<T> a) { return a.get(RNG.nextInt(a.size())); }
    public static <T> List<T> shuffle(List<T> a) { List<T> b = new ArrayList<>(a); Collections.shuffle(b, RNG); return b; }
    public static int gcd(int a, int b) { a = Math.abs(a); b = Math.abs(b); while (b != 0) { int t = a % b; a = b; b = t; } return a; }
    public static int lcm(int a, int b) { return a / gcd(a, b) * b; }
}
