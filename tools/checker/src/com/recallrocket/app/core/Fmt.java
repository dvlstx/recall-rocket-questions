package com.recallrocket.app.core;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Number and text formatting shared by questions and explanations. */
public final class Fmt {
    private Fmt() {}
    public static final String MINUS = "−";
    public static double clean(double x) { return Math.round(x * 1e9) / 1e9; }
    /** Plain number with a real minus sign and no trailing zeros. */
    public static String N(double x) {
        x = clean(x);
        if (x == 0) return "0";
        String s = Math.abs(x) < 1e15 && x == Math.rint(x) ? String.valueOf((long) Math.abs(x))
            : BigDecimal.valueOf(Math.abs(x)).stripTrailingZeros().toPlainString();
        return (x < 0 ? MINUS : "") + s;
    }
    /** Number in parentheses when negative, for substitution steps. */
    public static String P(double x) { return x < 0 ? "(" + N(x) + ")" : N(x); }
    public static String money(double x) {
        x = clean(x);
        return "$" + (x == Math.rint(x) ? String.valueOf((long) x) : String.format(Locale.US, "%.2f", x));
    }
    public static String comma(long n) { return NumberFormat.getIntegerInstance(Locale.US).format(n); }
    public static String fixed(double x, int places) { return String.format(Locale.US, "%." + places + "f", x); }
    private static final String SUP = "⁰¹²³⁴⁵⁶⁷⁸⁹";
    public static String sup(int n) {
        StringBuilder b = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray()) b.append(SUP.charAt(c - '0'));
        return b.toString();
    }
    public static String frac(int n, int d) { return n + "/" + d; }
    public static int[] simp(int n, int d) { int g = Rand.gcd(n, d); if (g == 0) g = 1; return new int[]{n / g, d / g}; }
    /** Simplest form, plus the mixed number when improper: "7/4 = 1 3/4". */
    public static String fshow(int n, int d) {
        int[] s = simp(n, d); n = s[0]; d = s[1];
        if (d == 1) return N(n);
        if (n > d) return n + "/" + d + " = " + (n / d) + " " + (n % d) + "/" + d;
        return n + "/" + d;
    }
    public static String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
    public static String plural(int n, String one, String many) { return n == 1 ? one : many; }
}
