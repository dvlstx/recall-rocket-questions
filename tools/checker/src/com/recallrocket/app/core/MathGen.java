package com.recallrocket.app.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.recallrocket.app.core.Fmt.MINUS;
import static com.recallrocket.app.core.Fmt.N;
import static com.recallrocket.app.core.Fmt.clean;
import static com.recallrocket.app.core.Fmt.comma;
import static com.recallrocket.app.core.Fmt.fshow;
import static com.recallrocket.app.core.Fmt.money;
import static com.recallrocket.app.core.Fmt.sup;
import static com.recallrocket.app.core.Rand.R;
import static com.recallrocket.app.core.Rand.chance;
import static com.recallrocket.app.core.Rand.gcd;
import static com.recallrocket.app.core.Rand.lcm;
import static com.recallrocket.app.core.Rand.pick;
import static com.recallrocket.app.core.Rand.pickI;
import static com.recallrocket.app.core.Rand.shuffle;

/** Sixth-grade math topics. Every question carries worked steps for when the answer is wrong. */
public final class MathGen {
    private MathGen() {}

    public static final class Topic {
        public final String id, name, desc, guide;
        private final Supplier<Question> g;
        Topic(String id, String name, String desc, String guide, Supplier<Question> g) { this.id = id; this.name = name; this.desc = desc; this.guide = guide; this.g = g; }
        public Question gen() {
            Question q = g.get();
            q.sid = "math"; q.topic = id;
            return q;
        }
    }

    public static final List<Topic> TOPICS = new ArrayList<>();
    public static final Map<String, Topic> BY_ID = new LinkedHashMap<>();

    private static void add(String id, String name, String desc, String guide, Supplier<Question> g) {
        Topic t = new Topic(id, name, desc, guide, g);
        TOPICS.add(t);
        BY_ID.put(id, t);
    }

    private static List<Object> L(Object... a) { return new ArrayList<>(Arrays.asList(a)); }
    private static String F(int n, int d) { return n + "/" + d; }
    private static List<String> simpStep(int n, int d) {
        int g = gcd(n, d);
        List<String> s = new ArrayList<>();
        if (g <= 1) return s;
        int a = n / g, b = d / g;
        s.add("Simplify: divide the top and bottom by " + g + " → " + (b == 1 ? String.valueOf(a) : F(a, b)));
        return s;
    }
    private static List<String> mixedNote(int n, int d) {
        int[] s = Fmt.simp(n, d); n = s[0]; d = s[1];
        List<String> out = new ArrayList<>();
        if (n > d && d > 1) out.add("As a mixed number: " + n + " ÷ " + d + " = " + (n / d) + " R" + (n % d) + ", so " + (n / d) + " " + F(n % d, d));
        return out;
    }
    private static String join(List<Integer> v, String sep) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < v.size(); i++) { if (i > 0) b.append(sep); b.append(N(v.get(i))); }
        return b.toString();
    }
    private static String rep(int times, String s, String sep) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < times; i++) { if (i > 0) b.append(sep); b.append(s); }
        return b.toString();
    }
    private static int places(double x) {
        if (clean(x) == Math.rint(clean(x))) return 0;
        BigDecimal b = BigDecimal.valueOf(clean(x)).stripTrailingZeros();
        return Math.max(0, b.scale());
    }

    static {
        /* ---------- 1. multiplication facts ---------- */
        add("mult", "Multiplication facts", "Facts 2–12, fast",
            "Aim to answer every fact from 2 × 2 to 12 × 12 in about 3 seconds.\n"
            + "• × 2: double it. × 4: double, then double again. × 8: double three times.\n"
            + "• × 5: half of × 10. 5 × 7 = half of 70 = 35.\n"
            + "• × 9: × 10, then take one group away. 9 × 7 = 70 − 7 = 63.\n"
            + "• × 11: × 10 plus one more group. × 12: × 10 plus × 2. 12 × 6 = 60 + 12 = 72.\n"
            + "• Stuck? Split a factor into friendly parts: 7 × 8 = 7 × 5 + 7 × 3 = 35 + 21 = 56.",
            () -> {
                int a = R(2, 12), b = R(2, 12);
                Question q = Question.num(a + " × " + b, a * b, String.valueOf(a * b));
                q.steps = multSteps(a, b);
                return q;
            });

        /* ---------- 2. division facts ---------- */
        add("div", "Division facts", "Use the fact family",
            "Every division fact hides a multiplication fact.\n"
            + "• 56 ÷ 8 asks “8 times what is 56?” Since 8 × 7 = 56, the answer is 7.\n"
            + "• Fact family: 7 × 8 = 56, 8 × 7 = 56, 56 ÷ 8 = 7, 56 ÷ 7 = 8.\n"
            + "• If you blank, skip-count by the divisor and count the jumps.",
            () -> {
                int a = R(2, 12), b = R(2, 12), c = a * b;
                Question q = Question.num(c + " ÷ " + b, a, String.valueOf(a));
                q.steps.add("Think multiplication: " + b + " × ? = " + c);
                if (a <= 8) {
                    List<Integer> sk = new ArrayList<>();
                    for (int i = 1; i <= a; i++) sk.add(b * i);
                    q.steps.add("Skip-count by " + b + ": " + join(sk, ", ") + " → that's " + a + " jumps");
                }
                q.steps.add(b + " × " + a + " = " + c + ", so " + c + " ÷ " + b + " = " + a);
                return q;
            });

        /* ---------- 3. exponents ---------- */
        add("pow", "Squares, cubes & exponents", "Powers and repeated multiplication",
            "An exponent tells how many times to use the base as a factor.\n"
            + "• 5³ = 5 × 5 × 5 = 125. The base is 5, the exponent is 3.\n"
            + "• Squares to know: 1, 4, 9, 16, 25, 36, 49, 64, 81, 100, 121, 144, 169, 196, 225.\n"
            + "• Cubes to know: 2³ = 8, 3³ = 27, 4³ = 64, 5³ = 125, 10³ = 1,000.\n"
            + "• Powers of 10: 10⁴ = 10,000 (four zeros).\n"
            + "• Most common mistake: 5³ is NOT 5 × 3.",
            () -> {
                String t = pick("sq", "sq", "cube", "two", "ten", "three");
                int b, e;
                if (t.equals("sq")) { b = R(2, 15); e = 2; }
                else if (t.equals("cube")) { b = pickI(2, 3, 4, 5, 10); e = 3; }
                else if (t.equals("two")) { b = 2; e = R(3, 6); }
                else if (t.equals("three")) { b = 3; e = R(2, 4); }
                else { b = 10; e = R(2, 6); }
                long v = (long) Math.pow(b, e);
                Question q = Question.num(b + sup(e), v, comma(v));
                q.steps.add(b + sup(e) + " means multiply " + b + " by itself " + e + " times: " + rep(e, String.valueOf(b), " × "));
                long run = b;
                for (int i = 1; i < e; i++) { q.steps.add(comma(run) + " × " + b + " = " + comma(run * b)); run *= b; }
                if (b == 10) q.steps.add("Shortcut: 10" + sup(e) + " is 1 followed by " + e + " zeros");
                if (b != e) q.steps.add("Careful: it is not " + b + " × " + e + " = " + (b * e) + ". The exponent counts how many " + b + "s you multiply.");
                return q;
            });

        /* ---------- 4. order of operations ---------- */
        add("ooo", "Order of operations", "Parentheses, exponents, × ÷, + −",
            "Work in this order. Many people remember it as PEMDAS.\n"
            + "• Parentheses (grouping) first.\n"
            + "• Exponents next.\n"
            + "• Multiply and Divide, whichever comes first going left to right.\n"
            + "• Add and Subtract, whichever comes first going left to right.\n"
            + "Example: 3 + 4 × 2² → 2² = 4 → 4 × 4 = 16 → 3 + 16 = 19.",
            () -> {
                int t = R(1, 8);
                String e; int ans; List<Object> s;
                if (t == 1) { int a = R(2, 20), b = R(2, 9), c = R(2, 9); e = a + " + " + b + " × " + c; ans = a + b * c; s = L("Multiply before you add: " + b + " × " + c + " = " + (b * c), "Now add: " + a + " + " + (b * c) + " = " + ans, "Adding first would give " + ((a + b) * c) + ", which is the classic mistake."); }
                else if (t == 2) { int a = R(2, 9), b = R(2, 9), c = R(2, 9); e = "(" + a + " + " + b + ") × " + c; ans = (a + b) * c; s = L("Parentheses first: " + a + " + " + b + " = " + (a + b), "Then multiply: " + (a + b) + " × " + c + " = " + ans); }
                else if (t == 3) { int a, b, c, d; do { a = R(3, 9); b = R(3, 9); c = R(2, 6); d = R(2, 6); } while (a * b <= c * d); e = a + " × " + b + " " + MINUS + " " + c + " × " + d; ans = a * b - c * d; s = L("Do both multiplications first: " + a + " × " + b + " = " + (a * b) + " and " + c + " × " + d + " = " + (c * d), "Then subtract: " + (a * b) + " " + MINUS + " " + (c * d) + " = " + ans); }
                else if (t == 4) { int a = R(2, 20), b = R(2, 9); e = a + " + " + b + "²"; ans = a + b * b; s = L("Exponent first: " + b + "² = " + b + " × " + b + " = " + (b * b), "Then add: " + a + " + " + (b * b) + " = " + ans); }
                else if (t == 5) { int c = R(2, 9), qq = R(2, 9), b = c * qq, a = qq + R(1, 20); e = a + " " + MINUS + " " + b + " ÷ " + c; ans = a - qq; s = L("Divide before you subtract: " + b + " ÷ " + c + " = " + qq, "Then subtract: " + a + " " + MINUS + " " + qq + " = " + ans); }
                else if (t == 6) { int b = R(2, 9), qq = R(2, 9), a = b * qq, c = R(2, 6); e = a + " ÷ " + b + " × " + c; ans = qq * c; s = L("× and ÷ are partners: work left to right", "First " + a + " ÷ " + b + " = " + qq, "Then " + qq + " × " + c + " = " + ans, "Doing " + b + " × " + c + " first is the trap."); }
                else if (t == 7) { int c = R(2, 6), qq = R(2, 9), b = R(1, 10), a = b + c * qq, d = R(1, 15); e = "(" + a + " " + MINUS + " " + b + ") ÷ " + c + " + " + d; ans = qq + d; s = L("Parentheses first: " + a + " " + MINUS + " " + b + " = " + (c * qq), "Divide: " + (c * qq) + " ÷ " + c + " = " + qq, "Add: " + qq + " + " + d + " = " + ans); }
                else { int a = R(2, 6), b = R(1, 6), c = R(1, 6), m = a * (b + c), d = R(1, m - 1); e = a + " × (" + b + " + " + c + ") " + MINUS + " " + d; ans = m - d; s = L("Parentheses first: " + b + " + " + c + " = " + (b + c), "Multiply: " + a + " × " + (b + c) + " = " + m, "Subtract: " + m + " " + MINUS + " " + d + " = " + ans); }
                Question q = Question.num(e, ans, String.valueOf(ans)).lead("Evaluate");
                q.steps = s;
                return q;
            });

        /* ---------- 5. GCF ---------- */
        add("gcf", "Greatest common factor", "Biggest factor two numbers share",
            "The GCF is the largest number that divides evenly into both numbers.\n"
            + "• List the factors of each number in pairs: 18 → 1 × 18, 2 × 9, 3 × 6.\n"
            + "• Circle the factors both lists share. Pick the biggest.\n"
            + "• Example: factors of 12 are 1, 2, 3, 4, 6, 12. Factors of 18 are 1, 2, 3, 6, 9, 18. GCF = 6.\n"
            + "• Use it to simplify fractions and to factor: 12 + 18 = 6(2 + 3).",
            () -> {
                int g, m, n, a, b;
                do { g = pickI(2, 3, 4, 5, 6, 7, 8, 9, 10, 12); m = R(1, 9); n = R(2, 10); a = g * m; b = g * n; } while (m == n || gcd(m, n) != 1 || a > 100 || b > 100 || a < 4);
                List<Integer> fa = factors(a), fb = factors(b), com = new ArrayList<>();
                for (int x : fa) if (fb.contains(x)) com.add(x);
                Question q = Question.num("GCF of " + a + " and " + b, g, String.valueOf(g)).lead("Greatest common factor");
                q.steps(
                    "List the factors of " + a + ": " + mark(fa, com),
                    "List the factors of " + b + ": " + mark(fb, com),
                    "Common factors (bold): " + join(com, ", "),
                    "The greatest one is " + g);
                return q;
            });

        /* ---------- 6. LCM ---------- */
        add("lcm", "Least common multiple", "Smallest multiple two numbers share",
            "The LCM is the smallest number that both numbers divide into.\n"
            + "• Count by each number until you find one that shows up on both lists.\n"
            + "• Example: 4 → 4, 8, 12. 6 → 6, 12. LCM = 12.\n"
            + "• Factors go into a number. Multiples come out of it (they're bigger or equal).\n"
            + "• Use the LCM when two things repeat on different schedules and you want to know when they line up.",
            () -> {
                int a, b, L;
                do { a = R(2, 12); b = R(2, 15); L = lcm(a, b); } while (a == b || L > 90 || (L == Math.max(a, b) && chance(.6)));
                List<Integer> ma = new ArrayList<>(), mb = new ArrayList<>();
                for (int k = a; k <= L; k += a) ma.add(k);
                for (int k = b; k <= L; k += b) mb.add(k);
                Question q = Question.num("LCM of " + a + " and " + b, L, String.valueOf(L)).lead("Least common multiple");
                q.steps("Count by " + a + "s: " + join(ma, ", "), "Count by " + b + "s: " + join(mb, ", "), "The first number on both lists is " + L);
                return q;
            });

        /* ---------- 7. fraction × and ÷ ---------- */
        add("frac", "Multiply & divide fractions", "Keep, change, flip",
            "Multiply: top × top, bottom × bottom, then simplify.\n"
            + "• 2/3 × 3/4 = 6/12 = 1/2\n"
            + "Divide: Keep, Change, Flip. Keep the first fraction, change ÷ to ×, flip the second (use its reciprocal).\n"
            + "• 3/4 ÷ 1/2 = 3/4 × 2/1 = 6/4 = 1 1/2\n"
            + "• A whole number is a fraction over 1: 3 = 3/1.\n"
            + "• Dividing by a fraction less than 1 makes the answer bigger. 3 ÷ 1/4 asks how many quarters are in 3 → 12.",
            () -> {
                String t = pick("mul", "mul", "div", "div", "wmul", "wdiv", "divw");
                int n, d; String p; List<Object> s = new ArrayList<>();
                if (t.equals("mul")) {
                    int b = R(2, 10), a = R(1, b - 1), e = R(2, 10), c = R(1, e - 1); n = a * c; d = b * e; p = F(a, b) + " × " + F(c, e);
                    s.add("Multiply the tops: " + a + " × " + c + " = " + n); s.add("Multiply the bottoms: " + b + " × " + e + " = " + d); s.add("That gives " + F(n, d)); s.addAll(simpStep(n, d));
                } else if (t.equals("div")) {
                    int b = R(2, 10), a = R(1, b - 1), e = R(2, 10), c = R(1, e - 1); n = a * e; d = b * c; p = F(a, b) + " ÷ " + F(c, e);
                    s.add("Keep " + F(a, b) + ", change ÷ to ×, flip " + F(c, e) + " to " + F(e, c)); s.add(F(a, b) + " × " + F(e, c) + ": tops " + a + " × " + e + " = " + n + ", bottoms " + b + " × " + c + " = " + d); s.add("That gives " + F(n, d)); s.addAll(simpStep(n, d)); s.addAll(mixedNote(n, d));
                } else if (t.equals("wmul")) {
                    int w = R(2, 12), e = R(2, 10), c = R(1, e - 1); n = w * c; d = e; p = w + " × " + F(c, e);
                    s.add("Write " + w + " as " + F(w, 1)); s.add("Tops: " + w + " × " + c + " = " + n + ". Bottoms: 1 × " + e + " = " + e); s.add("That gives " + F(n, d)); s.addAll(simpStep(n, d)); s.addAll(mixedNote(n, d));
                } else if (t.equals("wdiv")) {
                    int w = R(2, 6), e = R(2, 6), c; do { c = pickI(1, 1, 2, 3); } while (c >= e);
                    n = w * e; d = c; p = w + " ÷ " + F(c, e);
                    s.add("Keep " + w + ", change ÷ to ×, flip " + F(c, e) + " to " + F(e, c)); s.add(w + " × " + F(e, c) + " = " + F(n, c)); s.addAll(simpStep(n, d)); s.addAll(mixedNote(n, d));
                    if (c == 1) s.add("Picture it: there are " + e + " pieces of size " + F(1, e) + " in each whole, and " + w + " wholes → " + w + " × " + e + " = " + n);
                } else {
                    int b = R(2, 10), a = R(1, b - 1), w = R(2, 6); n = a; d = b * w; p = F(a, b) + " ÷ " + w;
                    s.add("Write " + w + " as " + F(w, 1) + " and flip it to " + F(1, w)); s.add(F(a, b) + " × " + F(1, w) + ": tops " + a + " × 1 = " + a + ", bottoms " + b + " × " + w + " = " + d); s.add("That gives " + F(n, d)); s.addAll(simpStep(n, d));
                }
                s.add("Answer: " + fshow(n, d));
                Question q = Question.num(p, (double) n / d, fshow(n, d));
                q.steps = s; q.frac = true; q.tip = "Type fractions like 3/4 or 1 1/2";
                return q;
            });

        /* ---------- 8. fraction / decimal / percent ---------- */
        add("fdp", "Fractions, decimals & percents", "Convert in your head",
            "• Fraction → decimal: divide top by bottom, or rename with a bottom of 100. 3/4 = 75/100 = 0.75.\n"
            + "• Decimal → percent: move the decimal point 2 places right. 0.75 = 75%.\n"
            + "• Percent → decimal: move it 2 places left. 8% = 0.08.\n"
            + "• Decimal → fraction: read the place value. 0.6 = six tenths = 6/10 = 3/5.\n"
            + "Memorize: 1/2 = 0.5 = 50%, 1/4 = 0.25 = 25%, 3/4 = 0.75 = 75%, 1/5 = 0.2 = 20%, 1/10 = 0.1 = 10%, 1/8 = 0.125 = 12.5%.",
            () -> {
                int[][] bench = {{1, 2}, {1, 4}, {3, 4}, {1, 5}, {2, 5}, {3, 5}, {4, 5}, {1, 10}, {3, 10}, {7, 10}, {9, 10}, {1, 8}, {3, 8}, {5, 8}, {7, 8}, {1, 20}, {3, 20}, {1, 25}, {3, 25}};
                int[] f = bench[R(0, bench.length - 1)];
                int n = f[0], d = f[1], t = R(1, 6);
                double dec = clean((double) n / d), pct = clean(dec * 100);
                int scale = 100 % d == 0 ? 100 : 1000, k = scale / d;
                String toHund = F(n, d) + " = " + F(n * k, scale) + " (multiply top and bottom by " + k + ")";
                Question q;
                if (t == 1) {
                    q = Question.num(F(n, d) + " as a decimal", dec, N(dec)).lead("Convert");
                    q.steps("Make the bottom " + scale + ": " + toHund, (n * k) + " " + (scale == 100 ? "hundredths" : "thousandths") + " = " + N(dec), "Or divide: " + n + " ÷ " + d + " = " + N(dec));
                } else if (t == 2) {
                    q = Question.num(F(n, d) + " as a percent", pct, N(pct) + "%").lead("Convert");
                    if (scale == 100) q.steps("Percent means “out of 100”", toHund, (n * k) + " out of 100 = " + N(pct) + "%");
                    else q.steps("Change to a decimal: " + n + " ÷ " + d + " = " + N(dec), "Move the decimal point 2 places right: " + N(pct) + "%");
                } else if (t == 3) {
                    int pl = places(dec), den = (int) Math.pow(10, pl), num = (int) Math.round(dec * den);
                    String unit = (den == 10 ? "tenth" : den == 100 ? "hundredth" : "thousandth") + (num == 1 ? "" : "s");
                    q = Question.num(N(dec) + " as a fraction", dec, F(n, d)).lead("Simplest form");
                    q.needFrac = true; q.frac = true;
                    q.steps.add("Read it: " + N(dec) + " is “" + num + " " + unit + "” → " + F(num, den));
                    q.steps.addAll(simpStep(num, den));
                } else if (t == 4) {
                    q = Question.num(N(pct) + "% as a decimal", dec, N(dec)).lead("Convert");
                    q.steps(N(pct) + "% means " + N(pct) + " out of 100", "Divide by 100: move the decimal point 2 places left → " + N(dec));
                } else if (t == 5 && pct == Math.rint(pct)) {
                    int ip = (int) pct;
                    q = Question.num(ip + "% as a fraction", dec, F(n, d)).lead("Simplest form");
                    q.needFrac = true; q.frac = true;
                    q.steps.add(ip + "% = " + F(ip, 100));
                    q.steps.addAll(simpStep(ip, 100));
                } else {
                    q = Question.num(N(dec) + " as a percent", pct, N(pct) + "%").lead("Convert");
                    q.steps("Multiply by 100: move the decimal point 2 places right", N(dec) + " → " + N(pct) + "%");
                }
                return q;
            });

        /* ---------- 9. percent problems ---------- */
        add("pct", "Percent problems", "Part, whole, and percent",
            "• Find the part: 30% of 70 → 10% is 7, so 30% is 3 × 7 = 21.\n"
            + "• Friendly percents: 50% = half, 25% = ÷ 4, 10% = ÷ 10, 5% = half of 10%.\n"
            + "• Find the whole: 12 is 25% of what? 25% is 1/4, so the whole is 12 × 4 = 48.\n"
            + "• Find the percent: 9 out of 20 → 9/20 = 45/100 = 45%.",
            () -> {
                String t = pick("part", "part", "part", "whole", "rate");
                if (t.equals("part")) {
                    int p = pickI(10, 20, 25, 50, 75, 5, 30, 40, 60, 80, 15);
                    int st = 100 / gcd(p, 100), lo = (int) Math.ceil(8.0 / st), n = st * R(lo, Math.max(lo, 300 / st));
                    double part = clean(p * n / 100.0);
                    Question q = Question.num(p + "% of " + n, part, N(part));
                    q.steps = pctSteps(p, n, part);
                    return q;
                }
                if (t.equals("whole")) {
                    int p = pickI(10, 20, 25, 50), k = 100 / p, part = R(2, 30), whole = part * k;
                    String word = k == 2 ? "half" : k == 4 ? "fourth" : k == 5 ? "fifth" : "tenth";
                    Question q = Question.num(part + " is " + p + "% of what number?", whole, String.valueOf(whole)).longText();
                    q.steps(p + "% = " + F(1, k) + ", so " + part + " is one " + word + " of the whole", "The whole is " + k + " times as big: " + part + " × " + k + " = " + whole, "Check: " + p + "% of " + whole + " = " + part);
                    return q;
                }
                int whole = pickI(4, 5, 10, 20, 25, 50), part = R(1, whole - 1), k = 100 / whole, p = part * k;
                Question q = Question.num(part + " out of " + whole + " is what percent?", p, p + "%").longText();
                q.steps("Write it as a fraction: " + F(part, whole), "Make the bottom 100 (× " + k + "): " + F(part * k, 100), p + " out of 100 = " + p + "%");
                return q;
            });

        /* ---------- 10. ratios & rates ---------- */
        add("ratio", "Ratios & unit rates", "Equivalent ratios, better buys",
            "• A ratio compares two amounts: 3 : 4, 3 to 4, or 3/4.\n"
            + "• Equivalent ratios: multiply or divide both parts by the same number. 2 : 3 = 8 : 12 (× 4).\n"
            + "• Unit rate: the amount for 1. $12 for 4 → 12 ÷ 4 = $3 each.\n"
            + "• Better buy: compare the unit prices. Lower price per item wins.\n"
            + "• Parts of a total: boys : girls = 2 : 3 with 20 kids → 5 parts, each part = 4, girls = 3 × 4 = 12.",
            () -> {
                String t = pick("eq", "eq", "unit", "unit", "buy", "part");
                if (t.equals("eq")) {
                    int a, b; do { a = R(1, 9); b = R(2, 9); } while (a == b || gcd(a, b) != 1);
                    int k = R(2, 8);
                    if (chance(.5)) {
                        Question q = Question.num(a + " : " + b + " = ? : " + (b * k), a * k, String.valueOf(a * k)).lead("Equivalent ratios");
                        q.steps(b + " × " + k + " = " + (b * k) + ", so the scale factor is " + k, "Do the same to the other part: " + a + " × " + k + " = " + (a * k), a + " : " + b + " = " + (a * k) + " : " + (b * k));
                        return q;
                    }
                    Question q = Question.num(a + " : " + b + " = " + (a * k) + " : ?", b * k, String.valueOf(b * k)).lead("Equivalent ratios");
                    q.steps(a + " × " + k + " = " + (a * k) + ", so the scale factor is " + k, "Do the same to the other part: " + b + " × " + k + " = " + (b * k));
                    return q;
                }
                if (t.equals("unit")) {
                    int c = R(0, 3), qn = R(2, 8);
                    double r;
                    String pr, ask, per;
                    if (c == 0) { r = Rand.pickD(1.5, 2, 2.5, 3, 4, 1.25, .75); pr = qn + " notebooks cost " + money(qn * r) + "."; ask = "What does 1 notebook cost?"; per = "notebooks"; }
                    else if (c == 1) { r = pickI(45, 50, 55, 60, 65); pr = "In " + qn + " hours, a car drives " + N(qn * r) + " miles."; ask = "How many miles per hour?"; per = "hours"; }
                    else if (c == 2) { r = pickI(12, 15, 18, 20, 25, 30); pr = "In " + qn + " days, Maya reads " + N(qn * r) + " pages."; ask = "How many pages per day?"; per = "days"; }
                    else { r = pickI(8, 12, 14, 21, 24); pr = "In " + qn + " games, a team scores " + N(qn * r) + " points."; ask = "How many points per game?"; per = "games"; }
                    double tot = clean(qn * r);
                    String show = c == 0 ? money(r) : N(r);
                    Question q = Question.num(pr, r, show).sub(ask).longText();
                    q.steps("A unit rate is the amount for 1. Divide the total by the number of " + per, (c == 0 ? money(tot) : N(tot)) + " ÷ " + qn + " = " + show);
                    return q;
                }
                if (t.equals("buy")) {
                    double[] opts = {.5, .75, 1, 1.25, 1.5, 2, 2.5, 3};
                    double ua, ub; do { ua = opts[R(0, 7)]; ub = opts[R(0, 7)]; } while (ua == ub);
                    int qa = R(2, 8), qb = R(2, 8);
                    double pa = clean(qa * ua), pb = clean(qb * ub);
                    String item = pick("granola bars", "pencils", "juice boxes", "markers");
                    String A = qa + " for " + money(pa), B = qb + " for " + money(pb);
                    Question q = Question.mc("Which is the better buy for " + item + "?", ua < ub ? A : B, ua < ub ? B : A).longText();
                    q.steps("Find the price for 1 of each", money(pa) + " ÷ " + qa + " = " + money(ua) + " each", money(pb) + " ÷ " + qb + " = " + money(ub) + " each", money(Math.min(ua, ub)) + " is less, so " + (ua < ub ? A : B) + " is the better buy");
                    return q;
                }
                String[][] pairs = {{"cats", "dogs"}, {"boys", "girls"}, {"red marbles", "blue marbles"}, {"fiction books", "nonfiction books"}};
                String[] pp = pairs[R(0, 3)];
                int a, b; do { a = R(1, 5); b = R(2, 7); } while (a == b || gcd(a, b) != 1);
                int k = R(2, 9), tot = (a + b) * k;
                Question q = Question.num("The ratio of " + pp[0] + " to " + pp[1] + " is " + a + " : " + b + ". There are " + tot + " in all. How many " + pp[1] + "?", b * k, String.valueOf(b * k)).longText();
                q.steps("Total parts: " + a + " + " + b + " = " + (a + b), "Each part is worth " + tot + " ÷ " + (a + b) + " = " + k, Fmt.cap(pp[1]) + " = " + b + " parts × " + k + " = " + (b * k));
                return q;
            });

        /* ---------- 11. units ---------- */
        add("units", "Measurement conversions", "Customary, metric, and time",
            "• Length: 12 in = 1 ft, 3 ft = 1 yd, 36 in = 1 yd, 5,280 ft = 1 mi.\n"
            + "• Weight: 16 oz = 1 lb, 2,000 lb = 1 ton.\n"
            + "• Capacity: 8 fl oz = 1 cup, 2 cups = 1 pint, 2 pints = 1 quart, 4 quarts = 1 gallon.\n"
            + "• Metric: 10 mm = 1 cm, 100 cm = 1 m, 1,000 m = 1 km, 1,000 g = 1 kg, 1,000 mL = 1 L.\n"
            + "• Time: 60 s = 1 min, 60 min = 1 hr, 24 hr = 1 day, 7 days = 1 week.\n"
            + "• Big unit → small unit: multiply. Small unit → big unit: divide.",
            () -> {
                String[][] U = {{"foot", "feet", "inch", "inches", "12"}, {"yard", "yards", "foot", "feet", "3"}, {"yard", "yards", "inch", "inches", "36"}, {"pound", "pounds", "ounce", "ounces", "16"}, {"ton", "tons", "pound", "pounds", "2000"}, {"gallon", "gallons", "quart", "quarts", "4"}, {"quart", "quarts", "pint", "pints", "2"}, {"pint", "pints", "cup", "cups", "2"}, {"cup", "cups", "fluid ounce", "fluid ounces", "8"}, {"hour", "hours", "minute", "minutes", "60"}, {"minute", "minutes", "second", "seconds", "60"}, {"day", "days", "hour", "hours", "24"}, {"week", "weeks", "day", "days", "7"}, {"meter", "meters", "centimeter", "centimeters", "100"}, {"kilometer", "kilometers", "meter", "meters", "1000"}, {"kilogram", "kilograms", "gram", "grams", "1000"}, {"liter", "liters", "milliliter", "milliliters", "1000"}, {"centimeter", "centimeters", "millimeter", "millimeters", "10"}, {"mile", "miles", "foot", "feet", "5280"}};
                String[] u = U[R(0, U.length - 1)];
                int f = Integer.parseInt(u[4]), t = R(1, 3), n = f >= 1000 ? R(2, 9) : R(2, 12);
                if (t == 1) { Question q = Question.num("1 " + u[0] + " = ? " + u[3], f, comma(f) + " " + u[3]).lead("Conversion fact"); q.steps("Memorize it: 1 " + u[0] + " = " + comma(f) + " " + u[3]); return q; }
                if (t == 2) { Question q = Question.num(n + " " + u[1] + " = ? " + u[3], n * f, comma((long) n * f) + " " + u[3]).lead("Convert"); q.steps("1 " + u[0] + " = " + comma(f) + " " + u[3], "Going to a smaller unit means more of them, so multiply", n + " × " + comma(f) + " = " + comma((long) n * f)); return q; }
                Question q = Question.num(comma((long) n * f) + " " + u[3] + " = ? " + u[1], n, n + " " + u[1]).lead("Convert");
                q.steps("1 " + u[0] + " = " + comma(f) + " " + u[3], "Going to a bigger unit means fewer of them, so divide", comma((long) n * f) + " ÷ " + comma(f) + " = " + n);
                return q;
            });

        /* ---------- 12. decimals ---------- */
        add("dec", "Decimal operations", "Add, subtract, multiply, divide",
            "• Add or subtract: line up the decimal points. Fill empty places with zeros. 10 − 3.6 → 10.0 − 3.6 = 6.4.\n"
            + "• Multiply: multiply like whole numbers, then count the total decimal places in both factors. 0.4 × 0.3 → 4 × 3 = 12 → two places → 0.12.\n"
            + "• Divide by a whole number: divide normally and bring the decimal point straight up. 4.8 ÷ 4 = 1.2.\n"
            + "• Divide by a decimal: move the point in both numbers until the divisor is whole. 7.5 ÷ 0.5 → 75 ÷ 5 = 15.",
            MathGen::decimals);

        /* ---------- 13. multi-digit division ---------- */
        add("ldiv", "Multi-digit division", "Partial quotients",
            "Partial quotients lets you take out easy chunks.\n"
            + "• 1,512 ÷ 24: 24 × 60 = 1,440. Left over: 1,512 − 1,440 = 72.\n"
            + "• 24 × 3 = 72. Left over: 0.\n"
            + "• Add the chunks: 60 + 3 = 63.\n"
            + "• Always check by multiplying: 24 × 63 = 1,512.",
            () -> {
                int d = R(12, 48), qq = R(12, 99), n = d * qq, t = qq / 10 * 10, r = qq - t;
                Question q = Question.num(comma(n) + " ÷ " + d, qq, String.valueOf(qq));
                q.steps("How many " + d + "s fit in " + comma(n) + "? Start with a friendly chunk of tens", d + " × " + t + " = " + comma((long) d * t), comma(n) + " " + MINUS + " " + comma((long) d * t) + " = " + (n - d * t));
                if (r > 0) q.steps(d + " × " + r + " = " + (d * r), (n - d * t) + " " + MINUS + " " + (d * r) + " = 0");
                q.steps("Add the chunks: " + t + (r > 0 ? " + " + r : "") + " = " + qq, "Check: " + d + " × " + qq + " = " + comma(n));
                return q;
            });

        /* ---------- 14. integers ---------- */
        add("int", "Integers & absolute value", "Negatives on the number line",
            "• Numbers increase as you move right on a number line. −2 > −9 because −2 is closer to 0.\n"
            + "• Opposites are the same distance from 0: 7 and −7.\n"
            + "• Absolute value is distance from 0: |−7| = 7. It is never negative.\n"
            + "• Real life: below zero, below sea level, losses, and debts are negative.\n"
            + "• Distance between −4 and 6: opposite sides of 0, so 4 + 6 = 10.",
            MathGen::integers);

        /* ---------- 15. coordinate plane ---------- */
        add("coord", "Coordinate plane", "Quadrants, distance, reflections",
            "• An ordered pair is (x, y): go left/right first, then up/down.\n"
            + "• Quadrants count counterclockwise from the top right: I (+, +), II (−, +), III (−, −), IV (+, −).\n"
            + "• Distance when x or y matches: compare the other coordinate. Opposite signs → add the absolute values. Same sign → subtract.\n"
            + "• Reflect across the x-axis: change the sign of y. Across the y-axis: change the sign of x.",
            MathGen::coordinates);

        /* ---------- 16. evaluate expressions ---------- */
        add("eval", "Evaluate expressions", "Substitute and simplify",
            "• A number next to a letter means multiply: 3x = 3 × x.\n"
            + "• Substitute the value, then follow the order of operations.\n"
            + "• Example: 2(a + 5) when a = 4 → 2(4 + 5) → 2 × 9 = 18.\n"
            + "• 4x² when x = 3 → square first: 3² = 9 → 4 × 9 = 36.",
            MathGen::evaluate);

        /* ---------- 17. expressions & properties ---------- */
        add("expr", "Expressions & properties", "Distribute, combine, translate",
            "• Distributive property: a(b + c) = ab + ac. 4(x + 3) = 4x + 12.\n"
            + "• Like terms have the same variable part. 3x + 2x = 5x, but 3x + 2 stays as it is.\n"
            + "• Factoring is distributing backward: 6x + 9 = 3(2x + 3).\n"
            + "• Key words: sum/more than/increased → +; difference/less than/decreased → −; product/times/twice → ×; quotient/divided by → ÷.\n"
            + "• “5 less than n” is n − 5, not 5 − n.\n"
            + "• In 7y + 3: 7 is the coefficient, y is the variable, 3 is the constant; there are 2 terms.",
            MathGen::expressions);

        /* ---------- 18. equations ---------- */
        add("eqn", "One-step equations", "Undo the operation",
            "• An equation is balanced like a scale. Whatever you do to one side, do to the other.\n"
            + "• Undo with the opposite operation: + ↔ −, × ↔ ÷.\n"
            + "• x + 7 = 12 → subtract 7 → x = 5. 4x = 28 → divide by 4 → x = 7. x/3 = 5 → multiply by 3 → x = 15.\n"
            + "• Always check by putting your answer back in.\n"
            + "• Inequalities: x > 3 means numbers bigger than 3 (open circle on a number line). x ≥ 3 includes 3 (closed circle).",
            MathGen::equations);

        /* ---------- 19. area & volume ---------- */
        add("area", "Area & volume", "Triangles, parallelograms, prisms",
            "• Rectangle: A = l × w. Parallelogram: A = b × h (the height is straight up and down, not the slanted side).\n"
            + "• Triangle: A = ½ × b × h, because it is half of a parallelogram.\n"
            + "• Trapezoid: A = ½ × (b₁ + b₂) × h.\n"
            + "• Volume of a rectangular prism: V = l × w × h, in cubic units.\n"
            + "• Surface area: add the areas of every face. A net (the box unfolded) helps you see them all. Cube: 6 × s².",
            MathGen::area);

        /* ---------- 20. statistics ---------- */
        add("stats", "Mean, median, mode, range", "Describe a data set",
            "• Mean (average): add all values, divide by how many there are.\n"
            + "• Median: put the values in order and find the middle. With two middle values, take the number halfway between them.\n"
            + "• Mode: the value that appears most often. There can be no mode or more than one.\n"
            + "• Range: greatest minus least. It shows how spread out the data are.\n"
            + "• An outlier pulls the mean toward it much more than it moves the median.",
            MathGen::stats);
    }

    private static List<Integer> factors(int n) { List<Integer> f = new ArrayList<>(); for (int i = 1; i <= n; i++) if (n % i == 0) f.add(i); return f; }
    private static String mark(List<Integer> list, List<Integer> com) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < list.size(); i++) { if (i > 0) b.append(", "); int x = list.get(i); b.append(com.contains(x) ? "**" + x + "**" : String.valueOf(x)); }
        return b.toString();
    }

    static List<Object> multSteps(int a, int b) {
        int p = a * b, x = Math.max(a, b), y = Math.min(a, b);
        List<Object> s = new ArrayList<>();
        if (a == 10 || b == 10) s.add("Times 10: put a zero on the end of " + (a == 10 ? b : a) + " → " + p);
        else if (a == 2 || b == 2) { int o = a == 2 ? b : a; s.add("Times 2 means double: " + o + " + " + o + " = " + p); }
        else if (a == 9 || b == 9) { int o = a == 9 ? b : a; s.add("Nine trick: " + o + " × 9 is " + o + " × 10 take away one " + o); s.add(o + " × 10 = " + o * 10); s.add(o * 10 + " " + MINUS + " " + o + " = " + p); }
        else if (a == 5 || b == 5) { int o = a == 5 ? b : a; s.add("Five trick: " + o + " × 5 is half of " + o + " × 10"); s.add(o + " × 10 = " + o * 10); s.add("Half of " + o * 10 + " = " + p); }
        else if (a == 11 || b == 11) { int o = a == 11 ? b : a; s.add("Split 11 into 10 + 1"); s.add(o + " × 10 = " + o * 10 + " and " + o + " × 1 = " + o); s.add(o * 10 + " + " + o + " = " + p); }
        else if (a == 12 || b == 12) { int o = a == 12 ? b : a; s.add("Split 12 into 10 + 2"); s.add(o + " × 10 = " + o * 10 + " and " + o + " × 2 = " + o * 2); s.add(o * 10 + " + " + o * 2 + " = " + p); }
        else if (a == 4 || b == 4) { int o = a == 4 ? b : a; s.add("Times 4 means double, then double again"); s.add(o + " × 2 = " + o * 2); s.add(o * 2 + " × 2 = " + p); }
        else if (x > 5) { s.add("Split " + x + " into 5 + " + (x - 5)); s.add(y + " × 5 = " + y * 5); s.add(y + " × " + (x - 5) + " = " + y * (x - 5)); s.add(y * 5 + " + " + y * (x - 5) + " = " + p); }
        else s.add("Add " + x + " groups of " + y + ": " + rep(x, String.valueOf(y), " + ") + " = " + p);
        s.add("So " + a + " × " + b + " = " + p + ". Fact family: " + p + " ÷ " + b + " = " + a);
        return s;
    }

    static List<Object> pctSteps(int p, int n, double part) {
        List<Object> s = new ArrayList<>();
        if (p == 50) s.add("50% is half: " + n + " ÷ 2 = " + N(part));
        else if (p == 25) s.add("25% is 1/4: " + n + " ÷ 4 = " + N(part));
        else if (p == 75) { s.add("75% is 3/4: " + n + " ÷ 4 = " + N(n / 4.0)); s.add(N(n / 4.0) + " × 3 = " + N(part)); }
        else if (p == 10) s.add("10% is 1/10: move the decimal point one place left → " + N(part));
        else if (p == 5) { s.add("10% of " + n + " = " + N(n / 10.0)); s.add("5% is half of that: " + N(part)); }
        else if (p == 15) { s.add("10% of " + n + " = " + N(n / 10.0)); s.add("5% is half of that: " + N(n / 20.0)); s.add("15% = 10% + 5% = " + N(part)); }
        else if (p % 10 == 0 && p < 100) { s.add("10% of " + n + " = " + N(n / 10.0)); s.add(p + "% is " + p / 10 + " groups of 10%: " + N(n / 10.0) + " × " + p / 10 + " = " + N(part)); }
        else { s.add(p + "% = " + N(p / 100.0)); s.add(N(p / 100.0) + " × " + n + " = " + N(part)); }
        s.add("Check: " + N(p / 100.0) + " × " + n + " = " + N(part));
        return s;
    }

    static Question decimals() {
        String t = pick("add", "sub", "mul", "mul", "div", "divw");
        if (t.equals("add") || t.equals("sub")) {
            double a = R(11, 999) / 10.0, b = R(101, 9999) / 100.0;
            if (chance(.3)) a = R(5, 30);
            if (t.equals("sub") && a < b) { double x = a; a = b; b = x; }
            int pl = Math.max(places(a), places(b));
            double ans = clean(t.equals("add") ? a + b : a - b);
            String op = t.equals("add") ? "+" : MINUS;
            Question q = Question.num(N(a) + " " + op + " " + N(b), ans, N(ans));
            q.steps("Line up the decimal points. Fill in zeros so both have " + pl + " decimal places: " + Fmt.fixed(a, pl) + " " + op + " " + Fmt.fixed(b, pl),
                (t.equals("add") ? "Add" : "Subtract") + " like whole numbers, keeping the point in line: " + Fmt.fixed(ans, pl), "Answer: " + N(ans));
            return q;
        }
        if (t.equals("mul")) {
            double a = Rand.pickD(R(1, 9) / 10.0, R(11, 99) / 10.0, R(2, 9)), b = Rand.pickD(R(1, 9) / 10.0, R(2, 9), R(11, 49) / 10.0);
            int pa = places(a), pb = places(b);
            if (pa + pb == 0) return decimals();
            long ai = Math.round(a * Math.pow(10, pa)), bi = Math.round(b * Math.pow(10, pb));
            double ans = clean(a * b);
            Question q = Question.num(N(a) + " × " + N(b), ans, N(ans));
            q.steps("Multiply as if there were no decimals: " + ai + " × " + bi + " = " + ai * bi, "Count decimal places in the factors: " + pa + " + " + pb + " = " + (pa + pb), "Give the answer " + (pa + pb) + " decimal place" + (pa + pb == 1 ? "" : "s") + ": " + N(ans));
            return q;
        }
        if (t.equals("div")) {
            double b = R(2, 9) / 10.0; int qq = R(2, 15); double a = clean(qq * b);
            Question q = Question.num(N(a) + " ÷ " + N(b), qq, String.valueOf(qq));
            q.steps("Make the divisor a whole number: move both decimal points 1 place right", N(a) + " ÷ " + N(b) + " becomes " + N(clean(a * 10)) + " ÷ " + N(clean(b * 10)), N(clean(a * 10)) + " ÷ " + N(clean(b * 10)) + " = " + qq);
            return q;
        }
        int b = R(2, 9), qi = R(11, 99); double qq = qi / 10.0, a = clean(qq * b);
        Question q = Question.num(N(a) + " ÷ " + b, qq, N(qq));
        q.steps("Divide like whole numbers: " + Math.round(a * 10) + " ÷ " + b + " = " + qi, "Put the decimal point straight up from where it sits in " + N(a) + ": " + N(qq), "Check: " + N(qq) + " × " + b + " = " + N(a));
        return q;
    }

    static Question integers() {
        String t = pick("abs", "opp", "cmp", "cmp", "dist", "ctx", "order");
        if (t.equals("abs")) {
            int v = -R(1, 40) * (chance(.8) ? 1 : -1);
            Question q = Question.num("|" + N(v) + "|", Math.abs(v), String.valueOf(Math.abs(v))).lead("Absolute value");
            q.neg = true;
            q.steps("Absolute value is the distance from 0, so it is never negative", N(v) + " is " + Math.abs(v) + " units from 0", "|" + N(v) + "| = " + Math.abs(v));
            return q;
        }
        if (t.equals("opp")) {
            int v = R(1, 50) * (chance(.5) ? -1 : 1);
            Question q = Question.num("The opposite of " + N(v), -v, N(-v));
            q.neg = true;
            q.steps("Opposites are the same distance from 0 on opposite sides", N(v) + " → " + N(-v));
            return q;
        }
        if (t.equals("cmp")) {
            int a, b; do { a = R(-15, 10); b = R(-15, 10); } while (a == b || (a >= 0 && b >= 0));
            int big = Math.max(a, b), small = Math.min(a, b);
            Question q = Question.mc("Which is greater?", N(big), N(small));
            q.steps("On a number line, numbers get greater as you move right", Figure.numline(Math.min(-1, small - 1), Math.max(1, big + 1), a, b),
                N(big) + " is to the right of " + N(small) + ", so " + N(big) + " > " + N(small),
                big < 0 ? "With two negatives, the one closer to 0 is greater" : "Any positive number (or 0) is greater than a negative");
            return q;
        }
        if (t.equals("dist")) {
            int a = -R(1, 9), b = chance(.6) ? R(1, 9) : -R(1, 9);
            if (a == b) b = R(1, 9);
            int lo = Math.min(a, b), hi = Math.max(a, b), d = hi - lo;
            Question q = Question.num("Distance from " + N(a) + " to " + N(b), d, String.valueOf(d)).lead("On a number line");
            q.steps.add(Figure.numline(Math.min(lo - 1, -1), Math.max(hi + 1, 1), a, b));
            if (b > 0) q.steps(N(a) + " is " + (-a) + " units from 0 and " + b + " is " + b + " units from 0", "They are on opposite sides of 0, so add: " + (-a) + " + " + b + " = " + d);
            else q.steps("Both are negative (same side of 0)", "Subtract their distances from 0: " + Math.abs(lo) + " " + MINUS + " " + Math.abs(hi) + " = " + d);
            return q;
        }
        if (t.equals("ctx")) {
            int n = R(3, 60);
            String[] ctx = {"A diver is " + n + " feet below sea level", "A loss of $" + n, n + " degrees below zero", "A gain of " + n + " yards", "A deposit of $" + n, n + " feet above sea level"};
            int i = R(0, 5), v = i < 3 ? -n : n;
            Question q = Question.mc(ctx[i] + ". Which integer shows this?", N(v), N(-v), N(v < 0 ? -n - 10 : n + 10), "0").longText();
            q.steps(v < 0 ? "Below, loss, and withdrawals are negative" : "Above, gain, and deposits are positive", "So it is " + N(v));
            return q;
        }
        List<Integer> vals = shuffle(Arrays.asList(R(-12, -6), R(-5, -1), 0, R(1, 9)));
        List<Integer> asc = new ArrayList<>(vals); asc.sort(Integer::compare);
        List<Integer> desc = new ArrayList<>(asc); java.util.Collections.reverse(desc);
        List<Integer> swap = Arrays.asList(asc.get(1), asc.get(0), asc.get(2), asc.get(3));
        List<Integer> byAbs = new ArrayList<>(asc); byAbs.sort((x, y) -> Integer.compare(Math.abs(x), Math.abs(y)));
        Question q = Question.mc("Order from least to greatest: " + join(vals, ", "), join(asc, ", "), join(desc, ", "), join(swap, ", "), join(byAbs, ", ")).longText();
        q.steps("The least is the farthest left on the number line (the most negative)", Figure.numline(Math.min(-1, asc.get(0) - 1), asc.get(3) + 1, asc.get(0), asc.get(1), asc.get(2), asc.get(3)), join(asc, ", "));
        return q;
    }

    private static int nz() { return R(1, 6) * (chance(.5) ? -1 : 1); }
    private static String pt(int x, int y) { return "(" + N(x) + ", " + N(y) + ")"; }

    static Question coordinates() {
        String t = pick("quad", "quad", "dist", "dist", "refl");
        if (t.equals("quad")) {
            int x = nz(), y = nz();
            String qd = x > 0 ? (y > 0 ? "I" : "IV") : (y > 0 ? "II" : "III");
            Question q = Question.mc(pt(x, y) + " is in which quadrant?", "Quadrant " + qd, "Quadrant I", "Quadrant II", "Quadrant III", "Quadrant IV");
            q.steps("x = " + N(x) + " is " + (x > 0 ? "positive (right)" : "negative (left)") + "; y = " + N(y) + " is " + (y > 0 ? "positive (up)" : "negative (down)"),
                "Signs (" + (x > 0 ? "+" : MINUS) + ", " + (y > 0 ? "+" : MINUS) + ") → Quadrant " + qd,
                "Quadrants go counterclockwise: I (+,+), II (" + MINUS + ",+), III (" + MINUS + "," + MINUS + "), IV (+," + MINUS + ")", Figure.grid(false, x, y));
            return q;
        }
        if (t.equals("dist")) {
            int c = nz(), a = nz(), b = nz();
            while (a == b) b = nz();
            boolean vert = chance(.5);
            int x1 = vert ? c : a, y1 = vert ? a : c, x2 = vert ? c : b, y2 = vert ? b : c, d = Math.abs(a - b);
            String how = (a > 0) != (b > 0)
                ? N(a) + " and " + N(b) + " are on opposite sides of 0, so add their distances: " + Math.abs(a) + " + " + Math.abs(b) + " = " + d
                : N(a) + " and " + N(b) + " are on the same side of 0, so subtract: " + Math.max(Math.abs(a), Math.abs(b)) + " " + MINUS + " " + Math.min(Math.abs(a), Math.abs(b)) + " = " + d;
            Question q = Question.num("Distance from " + pt(x1, y1) + " to " + pt(x2, y2), d, d + " units").longText();
            q.steps("Same " + (vert ? "x" : "y") + "-coordinate, so the points are on a " + (vert ? "vertical" : "horizontal") + " line", "Compare the " + (vert ? "y" : "x") + "-coordinates: " + N(a) + " and " + N(b), how, Figure.grid(true, x1, y1, x2, y2));
            return q;
        }
        int x = nz(), y = nz();
        boolean ax = chance(.5);
        int rx = ax ? x : -x, ry = ax ? -y : y;
        Question q = Question.mc("Reflect " + pt(x, y) + " across the " + (ax ? "x" : "y") + "-axis", pt(rx, ry), ax ? pt(-x, y) : pt(x, -y), pt(-x, -y), pt(y, x));
        q.steps(ax ? "Across the x-axis, the point flips up/down: x stays, y changes sign" : "Across the y-axis, the point flips left/right: y stays, x changes sign", pt(x, y) + " → " + pt(rx, ry), Figure.grid(false, x, y, rx, ry));
        return q;
    }

    static Question evaluate() {
        String v = pick("x", "n", "a", "m", "y", "k");
        int t = R(1, 7), x = R(2, 9);
        String p; int ans; List<Object> s; String sub = "when " + v + " = " + x;
        if (t == 1) { int a = R(2, 9), b = R(1, 20); p = a + v + " + " + b; ans = a * x + b; s = L(a + v + " means " + a + " × " + v, "Replace " + v + " with " + x + ": " + a + " × " + x + " + " + b, "Multiply first: " + (a * x) + " + " + b, "= " + ans); }
        else if (t == 2) { int a = R(2, 6), b = R(1, 9); p = a + "(" + v + " + " + b + ")"; ans = a * (x + b); s = L("Replace " + v + " with " + x + ": " + a + "(" + x + " + " + b + ")", "Parentheses first: " + x + " + " + b + " = " + (x + b), a + " × " + (x + b) + " = " + ans); }
        else if (t == 3) { int b = R(1, 20); p = v + "² + " + b; ans = x * x + b; s = L("Replace " + v + " with " + x + ": " + x + "² + " + b, x + "² = " + x + " × " + x + " = " + (x * x), (x * x) + " + " + b + " = " + ans); }
        else if (t == 4) { int a = R(3, 9), b = R(1, a * x - 1); p = a + v + " " + MINUS + " " + b; ans = a * x - b; s = L("Replace " + v + " with " + x + ": " + a + " × " + x + " " + MINUS + " " + b, (a * x) + " " + MINUS + " " + b + " = " + ans); }
        else if (t == 5) { int a = R(2, 6), qq = R(2, 9), b = R(1, 12), val = a * qq; p = v + "/" + a + " + " + b; ans = qq + b; sub = "when " + v + " = " + val; s = L("Replace " + v + " with " + val + ": " + val + "/" + a + " + " + b, val + " ÷ " + a + " = " + qq, qq + " + " + b + " = " + ans); }
        else if (t == 6) {
            int a = R(2, 5), b = R(2, 9), c = R(1, 4), y = R(2, 6);
            if (a * b - c * y <= 0) return evaluate();
            p = a + v + " " + MINUS + " " + c + "w"; ans = a * b - c * y; sub = "when " + v + " = " + b + " and w = " + y;
            s = L("Replace " + v + " with " + b + " and w with " + y + ": " + a + " × " + b + " " + MINUS + " " + c + " × " + y, "Multiply: " + (a * b) + " " + MINUS + " " + (c * y), "= " + ans);
        }
        else { int a = R(2, 4); p = a + v + "²"; ans = a * x * x; s = L("Exponent before multiplying: " + x + "² = " + (x * x), a + " × " + (x * x) + " = " + ans, "Not (" + a + " × " + x + ")² = " + (a * x) * (a * x)); }
        Question q = Question.num(p, ans, String.valueOf(ans)).sub(sub);
        q.steps = s;
        return q;
    }

    static Question expressions() {
        String v = pick("x", "n", "y", "a"), t = pick("dist", "dist2", "comb", "fact", "words", "words", "parts");
        if (t.equals("dist")) {
            int a = R(2, 9), b = R(2, 9);
            Question q = Question.mc(a + "(" + v + " + " + b + ") =", a + v + " + " + (a * b), a + v + " + " + b, v + " + " + (a * b), (a + b) + v).lead("Which expression is equivalent?");
            q.steps("Distributive property: multiply " + a + " by each term inside", a + " × " + v + " = " + a + v + " and " + a + " × " + b + " = " + (a * b), a + "(" + v + " + " + b + ") = " + a + v + " + " + (a * b));
            return q;
        }
        if (t.equals("dist2")) {
            int a = R(2, 6), b = R(2, 5), c = R(1, 9);
            Question q = Question.mc(a + "(" + b + v + " " + MINUS + " " + c + ") =", (a * b) + v + " " + MINUS + " " + (a * c), (a * b) + v + " " + MINUS + " " + c, (a + b) + v + " " + MINUS + " " + (a * c), (a * b) + v + " + " + (a * c)).lead("Which expression is equivalent?");
            q.steps("Multiply " + a + " by both terms inside", a + " × " + b + v + " = " + (a * b) + v + " and " + a + " × " + c + " = " + (a * c), "Keep the minus sign: " + (a * b) + v + " " + MINUS + " " + (a * c));
            return q;
        }
        if (t.equals("comb")) {
            int a = R(2, 9), b = R(1, 12), c = R(2, 9);
            Question q = Question.mc(a + v + " + " + b + " + " + c + v + " =", (a + c) + v + " + " + b, (a + b + c) + v, (a * c) + v + " + " + b, (a + c) + v + " + " + b + v).lead("Combine like terms");
            q.steps("Like terms have the same variable: " + a + v + " and " + c + v, "Add their coefficients: " + a + " + " + c + " = " + (a + c), "The constant " + b + " has no " + v + ", so it stays separate: " + (a + c) + v + " + " + b);
            return q;
        }
        if (t.equals("fact")) {
            int g, m, n; do { g = R(2, 6); m = R(2, 6); n = R(1, 9); } while (gcd(m, n) != 1 || m == g);
            Question q = Question.mc((g * m) + v + " + " + (g * n) + " =", g + "(" + m + v + " + " + n + ")", g + "(" + m + v + " + " + (g * n) + ")", (g * m) + "(" + v + " + " + n + ")", m + "(" + g + v + " + " + n + ")").lead("Factor out the GCF");
            q.steps("The GCF of " + (g * m) + " and " + (g * n) + " is " + g, (g * m) + v + " ÷ " + g + " = " + m + v + " and " + (g * n) + " ÷ " + g + " = " + n, "So " + (g * m) + v + " + " + (g * n) + " = " + g + "(" + m + v + " + " + n + ")", "Check by distributing: " + g + " × " + m + v + " + " + g + " × " + n + " = " + (g * m) + v + " + " + (g * n));
            return q;
        }
        if (t.equals("words")) {
            int k = R(2, 9), j = R(2, 9), w = R(0, 5);
            String[][] W = {
                {k + " more than " + v, v + " + " + k, k + v, v + " " + MINUS + " " + k, k + " " + MINUS + " " + v, "“More than” means add"},
                {k + " less than " + v, v + " " + MINUS + " " + k, k + " " + MINUS + " " + v, k + v, v + " + " + k, "“Less than” means subtract, and the order flips: start with " + v + ", then take away " + k},
                {"the product of " + k + " and " + v, k + v, k + " + " + v, v + " " + MINUS + " " + k, v + " ÷ " + k, "“Product” means multiply"},
                {v + " divided by " + k, v + " ÷ " + k, k + " ÷ " + v, k + v, v + " " + MINUS + " " + k, "“Divided by” keeps the order: " + v + " first"},
                {"twice " + v + ", increased by " + k, "2" + v + " + " + k, "2(" + v + " + " + k + ")", v + " + " + (k + 2), k + v + " + 2", "“Twice” means 2 times; “increased by” means add after"},
                {j + " times the sum of " + v + " and " + k, j + "(" + v + " + " + k + ")", j + v + " + " + k, j + " + " + v + " + " + k, v + " + " + (j * k), "“The sum of…” is grouped, so it goes in parentheses before multiplying"}};
            String[] r = W[w];
            Question q = Question.mc("Write: " + r[0], r[1], r[2], r[3], r[4]).lead("Words to expression");
            q.steps(r[5], r[0] + " → " + r[1]);
            return q;
        }
        int a = R(2, 9), b = R(2, 9), c = R(1, 12);
        String e = a + v + " + " + b + "w " + MINUS + " " + c, ask = pick("coef", "const", "terms");
        if (ask.equals("coef")) { Question q = Question.mc("In " + e + ", what is the coefficient of " + v + "?", String.valueOf(a), String.valueOf(b), String.valueOf(c), v).longText(); q.steps("A coefficient is the number multiplying a variable", "In " + a + v + ", the coefficient is " + a); return q; }
        if (ask.equals("const")) { Question q = Question.mc("In " + e + ", what is the constant?", String.valueOf(c), String.valueOf(a), String.valueOf(b), b + "w").longText(); q.steps("A constant is a term with no variable", c + " has no variable, so it is the constant (it is being subtracted)"); return q; }
        Question q = Question.mc("How many terms are in " + e + "?", "3", "2", "4", "5").longText();
        q.steps("Terms are separated by + and " + MINUS + " signs", a + v + ", " + b + "w, and " + c + " → 3 terms");
        return q;
    }

    static Question equations() {
        String v = pick("x", "n", "y", "m", "k"), t = pick("add", "sub", "mul", "div", "add", "mul", "ineq");
        if (t.equals("add")) {
            boolean dec = chance(.25);
            double a = dec ? R(1, 9) + .5 : R(2, 30), x = dec ? R(1, 20) + .25 : R(1, 40), b = clean(a + x);
            Question q = Question.num(v + " + " + N(a) + " = " + N(b), x, N(x)).lead("Solve for " + v);
            q.steps(N(a) + " is added to " + v + ". Undo it by subtracting " + N(a) + " from both sides", v + " = " + N(b) + " " + MINUS + " " + N(a) + " = " + N(x), "Check: " + N(x) + " + " + N(a) + " = " + N(b));
            return q;
        }
        if (t.equals("sub")) {
            int a = R(2, 30), x = R(a + 1, a + 40), b = x - a;
            Question q = Question.num(v + " " + MINUS + " " + a + " = " + b, x, String.valueOf(x)).lead("Solve for " + v);
            q.steps(a + " is subtracted from " + v + ". Undo it by adding " + a + " to both sides", v + " = " + b + " + " + a + " = " + x, "Check: " + x + " " + MINUS + " " + a + " = " + b);
            return q;
        }
        if (t.equals("mul")) {
            int a = R(2, 12), x = R(2, 12), b = a * x;
            Question q = Question.num(a + v + " = " + b, x, String.valueOf(x)).lead("Solve for " + v);
            q.steps(a + v + " means " + a + " × " + v + ". Undo it by dividing both sides by " + a, v + " = " + b + " ÷ " + a + " = " + x, "Check: " + a + " × " + x + " = " + b);
            return q;
        }
        if (t.equals("div")) {
            int a = R(2, 9), b = R(2, 12), x = a * b;
            Question q = Question.num(v + "/" + a + " = " + b, x, String.valueOf(x)).lead("Solve for " + v);
            q.steps(v + " is divided by " + a + ". Undo it by multiplying both sides by " + a, v + " = " + b + " × " + a + " = " + x, "Check: " + x + " ÷ " + a + " = " + b);
            return q;
        }
        int a = R(2, 15), th = R(2, 20), b = th + a;
        boolean strict = chance(.5);
        String sym = strict ? ">" : "≥";
        int ok = strict ? th + R(1, 4) : th;
        Question q = Question.mc("Which value of " + v + " makes " + v + " + " + a + " " + sym + " " + b + " true?", String.valueOf(ok), String.valueOf(th - R(1, 3)), String.valueOf(th - R(4, 8)), String.valueOf(strict ? th : th - R(9, 12))).longText();
        q.steps("Solve it like an equation: subtract " + a + " from both sides → " + v + " " + sym + " " + th,
            strict ? v + " must be greater than " + th + ". " + th + " itself doesn't work, since " + th + " + " + a + " = " + b + ", which is not greater than " + b : v + " can be " + th + " or anything greater",
            "So " + ok + " works");
        return q;
    }

    static Question area() {
        String u = pick("cm", "in", "ft", "m"), t = pick("rect", "tri", "tri", "para", "trap", "box", "box", "cube", "sa");
        if (t.equals("rect")) {
            int l = R(3, 15), w = R(2, 12);
            Question q = Question.num("Area of the rectangle", l * w, l * w + " " + u + "²");
            q.fig = Figure.shape("rect", l + " " + u, w + " " + u);
            q.steps("A = length × width", "A = " + l + " × " + w + " = " + l * w, "Area is in square units: " + l * w + " " + u + "²");
            return q;
        }
        if (t.equals("tri")) {
            int b, h; do { b = R(4, 16); h = R(3, 12); } while ((b * h) % 2 != 0);
            Question q = Question.num("Area of the triangle", b * h / 2, b * h / 2 + " " + u + "²");
            q.fig = Figure.shape("tri", b + " " + u, h + " " + u);
            q.steps("A triangle is half of a parallelogram: A = ½ × base × height", "Base × height = " + b + " × " + h + " = " + b * h, "Half of " + b * h + " = " + b * h / 2, "Area = " + b * h / 2 + " " + u + "²");
            return q;
        }
        if (t.equals("para")) {
            int b = R(4, 14), h = R(3, 10), s = h + R(1, 3);
            Question q = Question.num("Area of the parallelogram", b * h, b * h + " " + u + "²");
            q.fig = Figure.shape("para", b + " " + u, h + " " + u, s + " " + u);
            q.steps("A = base × height. Use the dashed height, not the slanted side (" + s + ")", "A = " + b + " × " + h + " = " + b * h, "Area = " + b * h + " " + u + "²");
            return q;
        }
        if (t.equals("trap")) {
            int a, b, h; do { a = R(3, 10); b = a + R(2, 8); h = R(2, 10); } while (((a + b) * h) % 2 != 0);
            int A = (a + b) * h / 2;
            Question q = Question.num("Area of the trapezoid", A, A + " " + u + "²");
            q.fig = Figure.shape("trap", a + " " + u, b + " " + u, h + " " + u);
            q.steps("A = ½ × (base 1 + base 2) × height", "Add the bases: " + a + " + " + b + " = " + (a + b), "Multiply by the height: " + (a + b) + " × " + h + " = " + (a + b) * h, "Take half: " + A + " " + u + "²");
            return q;
        }
        if (t.equals("box")) {
            int l = R(2, 10), w = R(2, 8), hi = R(2, 9);
            boolean half = chance(.3) && (l * w) % 2 == 0;
            double h = half ? hi + .5 : hi, V = clean(l * w * h);
            String hs = half ? hi + "½" : String.valueOf(hi);
            Question q = Question.num("Volume of the rectangular prism", V, N(V) + " " + u + "³");
            q.fig = Figure.shape("box", l + " " + u, w + " " + u, hs + " " + u);
            q.steps("V = length × width × height", l + " × " + w + " = " + l * w,
                l * w + " × " + hs + " = " + N(V) + (half ? " (" + l * w + " × " + hi + " = " + l * w * hi + ", plus half of " + l * w + " = " + l * w / 2 + ")" : ""),
                "Volume is in cubic units: " + N(V) + " " + u + "³");
            return q;
        }
        if (t.equals("cube")) {
            int s = R(2, 9);
            Question q = Question.num("Surface area of a cube with edges of " + s + " " + u, 6 * s * s, 6 * s * s + " " + u + "²").longText();
            q.fig = Figure.shape("box", s + " " + u, s + " " + u, s + " " + u);
            q.steps("A cube has 6 square faces that are all the same", "One face: " + s + " × " + s + " = " + s * s, "6 faces: 6 × " + s * s + " = " + 6 * s * s + " " + u + "²");
            return q;
        }
        int l = R(2, 8), w = R(2, 6), h = R(2, 6), SA = 2 * (l * w + l * h + w * h);
        Question q = Question.num("Surface area of the prism", SA, SA + " " + u + "²");
        q.fig = Figure.shape("box", l + " " + u, w + " " + u, h + " " + u);
        q.steps("A rectangular prism has 3 pairs of matching faces (think of its net)", "Top & bottom: 2 × (" + l + " × " + w + ") = " + 2 * l * w, "Front & back: 2 × (" + l + " × " + h + ") = " + 2 * l * h, "Left & right: 2 × (" + w + " × " + h + ") = " + 2 * w * h, "Total: " + 2 * l * w + " + " + 2 * l * h + " + " + 2 * w * h + " = " + SA + " " + u + "²");
        return q;
    }

    static Question stats() {
        String t = pick("mean", "median", "mode", "range");
        int n = pickI(5, 6, 7);
        if (t.equals("mean")) {
            List<Integer> d; int m;
            while (true) {
                m = R(4, 15); d = new ArrayList<>(); int sum = 0;
                for (int i = 0; i < n - 1; i++) { int v = Math.max(1, m + R(-6, 6)); d.add(v); sum += v; }
                int last = n * m - sum;
                if (last >= 1 && last <= 25) { d.add(last); break; }
            }
            d = shuffle(d);
            int S = 0; for (int v : d) S += v;
            Question q = Question.num("Mean of " + join(d, ", "), (double) S / n, N((double) S / n)).longText();
            q.steps("Add all the values: " + join(d, " + ") + " = " + S, "Divide by how many there are (" + n + "): " + S + " ÷ " + n + " = " + N((double) S / n));
            return q;
        }
        if (t.equals("mode")) {
            List<Integer> pool = new ArrayList<>(); for (int i = 1; i <= 20; i++) pool.add(i);
            List<Integer> base = shuffle(pool).subList(0, n - 1);
            int md = pick(base);
            List<Integer> d = new ArrayList<>(base); d.add(md); d = shuffle(d);
            List<Integer> s = new ArrayList<>(d); s.sort(Integer::compare);
            Question q = Question.num("Mode of " + join(d, ", "), md, String.valueOf(md)).longText();
            q.steps("The mode is the value that appears most often", "In order: " + join(s, ", "), md + " appears twice; every other value appears once. Mode = " + md);
            return q;
        }
        List<Integer> d = new ArrayList<>(); for (int i = 0; i < n; i++) d.add(R(1, 30));
        List<Integer> s = new ArrayList<>(d); s.sort(Integer::compare);
        if (t.equals("range")) {
            int r = s.get(n - 1) - s.get(0);
            Question q = Question.num("Range of " + join(d, ", "), r, String.valueOf(r)).longText();
            q.steps("Range = greatest " + MINUS + " least", "Greatest is " + s.get(n - 1) + ", least is " + s.get(0), s.get(n - 1) + " " + MINUS + " " + s.get(0) + " = " + r);
            return q;
        }
        double med = n % 2 == 1 ? s.get((n - 1) / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2.0;
        Question q = Question.num("Median of " + join(d, ", "), med, N(med)).longText();
        q.steps("Put the values in order: " + join(s, ", "));
        if (n % 2 == 1) q.steps("There are " + n + " values, so the middle one is number " + (n + 1) / 2 + ": " + N(med));
        else q.steps("There are " + n + " values, so there are two middle values: " + s.get(n / 2 - 1) + " and " + s.get(n / 2), "Find the number halfway between them: (" + s.get(n / 2 - 1) + " + " + s.get(n / 2) + ") ÷ 2 = " + N(med));
        return q;
    }
}
