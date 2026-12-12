package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static com.recallrocket.app.core.Fmt.N;
import static com.recallrocket.app.core.Fmt.clean;
import static com.recallrocket.app.core.Rand.R;
import static com.recallrocket.app.core.Rand.gcd;
import static com.recallrocket.app.core.Rand.pick;
import static com.recallrocket.app.core.Rand.pickI;

/** Math word problems written to be read aloud, made fresh each time, with worked steps. */
public final class QrMath {
    private QrMath() {}

    private static int seq = 0;
    private static final String[] ORD = {"", "", "half", "third", "fourth", "fifth", "sixth", "", "eighth"};

    private static QrItem item(String text, double num, String show, String... steps) {
        QrItem q = new QrItem();
        q.id = "mg:" + System.currentTimeMillis() + ":" + (seq++);
        q.cat = "math"; q.gen = true; q.text = text; q.num = num; q.ans = show;
        q.acc.add(show);
        q.steps.addAll(Arrays.asList(steps));
        return q;
    }
    private static String fr(int n, int d) { int g = gcd(n, d); n /= g; d /= g; return d == 1 ? String.valueOf(n) : n + "/" + d; }
    private static String list(List<Integer> v) { StringBuilder b = new StringBuilder(); for (int i = 0; i < v.size(); i++) { if (i > 0) b.append(", "); b.append(v.get(i)); } return b.toString(); }
    private static String neg(int x) { return x < 0 ? "negative " + (-x) : String.valueOf(x); }

    public static final List<Supplier<QrItem>> GENS = new ArrayList<>();
    static {
        GENS.add(() -> { int p = pickI(110, 120, 125, 150, 175, 200, 250, 300), st = 100 / gcd(p, 100), n = st * R(Math.max(1, (int) Math.ceil(20.0 / st)), 160 / st), a = p * n / 100;
            return item("Percents can be greater than one hundred. A school band had " + n + " members last year. This year it has " + p + " percent as many members as last year. How many members does the band have this year?", a, String.valueOf(a),
                p + "% = " + N(p / 100.0) + " as a decimal", N(p / 100.0) + " × " + n + " = " + a, p + "% is more than 100%, so the answer is more than " + n); });
        GENS.add(() -> { int d = R(3, 9), w = R(2, 9), r = R(1, d - 1), n = w * d + r;
            return item("An improper fraction has a numerator greater than its denominator. Written as a mixed number, what is " + n + " over " + d + "?", (double) n / d, w + " " + r + "/" + d,
                "Divide " + n + " by " + d + ": " + n + " ÷ " + d + " = " + w + " remainder " + r, "The whole number is " + w + ", and the remainder " + r + " goes over " + d, n + "/" + d + " = " + w + " " + r + "/" + d); });
        GENS.add(() -> { int k = pickI(2, 3, 4, 6, 8), w = R(2, 9);
            return item("Maria is serving " + w + " pizzas at a party. If every guest gets one " + ORD[k] + " of a pizza, how many guests can she serve?", w * k, String.valueOf(w * k),
                "This is " + w + " ÷ 1/" + k, "Dividing by 1/" + k + " is the same as multiplying by " + k, w + " × " + k + " = " + (w * k) + " guests"); });
        GENS.add(() -> { int r = pickI(22, 24, 25, 28, 30, 32, 35), g = R(4, 9), g2 = R(10, 16);
            return item("A car travels " + (r * g) + " miles on " + g + " gallons of gas. At the same rate, how many miles can it travel on " + g2 + " gallons?", r * g2, String.valueOf(r * g2),
                "Unit rate: " + (r * g) + " ÷ " + g + " = " + r + " miles per gallon", r + " × " + g2 + " = " + (r * g2) + " miles"); });
        GENS.add(() -> { int s = pickI(10, 20, 25, 40, 50); double d = R(2, 9) + Rand.pickD(0, .5);
            return item("On a map, one inch represents " + s + " miles. Two cities are " + N(d) + " inches apart on the map. How many miles apart are the actual cities?", s * d, N(s * d),
                "Each inch is " + s + " miles", N(d) + " × " + s + " = " + N(s * d) + " miles"); });
        GENS.add(() -> { int[][] pairs = {{8, 10}, {6, 8}, {10, 12}, {6, 10}, {8, 12}, {4, 6}, {9, 12}, {6, 9}}; int[] p = pairs[R(0, 7)]; int a = p[0], b = p[1], L = Rand.lcm(a, b);
            List<Integer> ma = new ArrayList<>(), mb = new ArrayList<>(); for (int k = a; k <= L; k += a) ma.add(k); for (int k = b; k <= L; k += b) mb.add(k);
            return item("Hot dogs are sold in packages of " + a + ", and buns are sold in packages of " + b + ". What is the smallest number of hot dogs you could buy so that you have exactly the same number of hot dogs and buns?", L, String.valueOf(L),
                "You need the least common multiple of " + a + " and " + b, "Multiples of " + a + ": " + list(ma), "Multiples of " + b + ": " + list(mb), "The first one on both lists is " + L); });
        GENS.add(() -> { int g, m, n; do { g = pickI(4, 6, 8, 9, 12); m = R(2, 7); n = R(2, 7); } while (m == n || gcd(m, n) != 1);
            return item("A teacher has " + (g * m) + " pencils and " + (g * n) + " erasers. She wants to make identical supply kits that use all of them with nothing left over. What is the greatest number of kits she can make?", g, String.valueOf(g),
                "You need the greatest common factor of " + (g * m) + " and " + (g * n), (g * m) + " = " + g + " × " + m + " and " + (g * n) + " = " + g + " × " + n + ", and " + m + " and " + n + " share no other factor", "GCF = " + g + ", so " + g + " kits, each with " + m + " pencils and " + n + " erasers"); });
        GENS.add(() -> { int[][] ps = {{11, 13, 17, 19}, {23, 29}, {31, 37}, {41, 43, 47}}; int i = R(0, 3), lo = 10 + i * 10, s = 0; StringBuilder add = new StringBuilder(); List<Integer> pl = new ArrayList<>();
            for (int p : ps[i]) { s += p; pl.add(p); if (add.length() > 0) add.append(" + "); add.append(p); }
            return item("A prime number has exactly two factors, one and itself. What is the sum of all the prime numbers between " + lo + " and " + (lo + 10) + "?", s, String.valueOf(s),
                "Primes between " + lo + " and " + (lo + 10) + ": " + list(pl), add + " = " + s); });
        GENS.add(() -> { int a = R(3, 15), rise = R(a + 1, a + 20);
            return item("At six in the morning the temperature was negative " + a + " degrees Fahrenheit. By noon it had risen " + rise + " degrees. What was the temperature at noon?", rise - a, (rise - a) + "°F",
                "Start at −" + a, "Rising " + a + " degrees brings it to 0", rise + " − " + a + " = " + (rise - a) + " more degrees, so " + (rise - a) + "°F"); });
        GENS.add(() -> { int a = R(5, 40), b = R(2, 30);
            return item("Absolute value is a number's distance from zero. What is the absolute value of negative " + a + " plus the absolute value of " + b + "?", a + b, String.valueOf(a + b),
                "|−" + a + "| = " + a, "|" + b + "| = " + b, a + " + " + b + " = " + (a + b)); });
        GENS.add(() -> { int a, n, b, c; do { a = R(2, 6); n = R(3, 15); b = R(1, 12); c = a * n - b; } while (c <= 0);
            return item(b + " less than " + a + " times a number is " + c + ". What is the number?", n, String.valueOf(n),
                "Write an equation: " + a + "n − " + b + " = " + c, "Add " + b + " to both sides: " + a + "n = " + (c + b), "Divide by " + a + ": n = " + n); });
        GENS.add(() -> { int n, a, b; do { n = R(2, 6); a = R(2, 5); b = R(1, 20); } while (a * n * n - b <= 0);
            return item("What is the value of the expression " + a + " n squared minus " + b + " when n equals " + n + "?", a * n * n - b, String.valueOf(a * n * n - b),
                "Square first: " + n + "² = " + n * n, "Multiply: " + a + " × " + n * n + " = " + a * n * n, "Subtract: " + a * n * n + " − " + b + " = " + (a * n * n - b)); });
        GENS.add(() -> { int a, b; do { a = R(3, 15); b = R(3, 15); } while ((a * b) % 2 != 0);
            return item("A right triangle has legs that measure " + a + " centimeters and " + b + " centimeters. In square centimeters, what is the area of the triangle?", a * b / 2, String.valueOf(a * b / 2),
                "The two legs of a right triangle are its base and height", "A = ½ × " + a + " × " + b, a + " × " + b + " = " + a * b + ", and half of that is " + a * b / 2); });
        GENS.add(() -> { int l = R(5, 15), w = R(2, l - 1), P = 2 * (l + w);
            return item("A rectangle has a perimeter of " + P + " meters and a length of " + l + " meters. In square meters, what is its area?", l * w, String.valueOf(l * w),
                "Perimeter = 2 × (length + width), so length + width = " + P + " ÷ 2 = " + (l + w), "Width = " + (l + w) + " − " + l + " = " + w, "Area = " + l + " × " + w + " = " + l * w); });
        GENS.add(() -> { int a, b, h; do { a = R(4, 12); b = a + R(2, 8); h = R(2, 10); } while (((a + b) * h) % 2 != 0); int A = (a + b) * h / 2;
            return item("A trapezoid has bases of " + a + " inches and " + b + " inches and a height of " + h + " inches. In square inches, what is its area?", A, String.valueOf(A),
                "A = ½ × (base 1 + base 2) × height", a + " + " + b + " = " + (a + b), (a + b) + " × " + h + " = " + (a + b) * h, "Half of " + (a + b) * h + " = " + A); });
        GENS.add(() -> { int r = pickI(1, 2, 3, 5, 10), h = R(2, 10); double V = clean(3.14 * r * r * h), base = clean(3.14 * r * r);
            return item("Using 3.14 for pi, what is the volume in cubic feet of a cylinder with a radius of " + r + " feet and a height of " + h + " feet?", V, N(V),
                "V = π × radius² × height", "radius² = " + r + " × " + r + " = " + r * r, "3.14 × " + r * r + " = " + N(base), N(base) + " × " + h + " = " + N(V)); });
        GENS.add(() -> { int s = pickI(3, 6, 9, 12), h = R(2, 10), V = s * s * h / 3;
            return item("A pyramid has a square base with sides of " + s + " centimeters and a height of " + h + " centimeters. In cubic centimeters, what is the volume of the pyramid?", V, String.valueOf(V),
                "V = ⅓ × base area × height", "Base area = " + s + " × " + s + " = " + s * s, s * s + " × " + h + " = " + s * s * h, "⅓ of " + s * s * h + " = " + V); });
        GENS.add(() -> { int s = R(2, 9);
            return item("A cube has edges that are " + s + " inches long. In square inches, what is the total surface area of the cube?", 6 * s * s, String.valueOf(6 * s * s),
                "A cube has 6 square faces", "One face: " + s + " × " + s + " = " + s * s, "6 × " + s * s + " = " + 6 * s * s); });
        GENS.add(() -> { int m, a, b, c, x; do { m = R(78, 94); a = m + R(-8, 8); b = m + R(-8, 8); c = m + R(-8, 8); x = 4 * m - a - b - c; } while (x < 60 || x > 100);
            return item("The mean of four test scores is " + m + ". Three of the scores are " + a + ", " + b + ", and " + c + ". What is the fourth score?", x, String.valueOf(x),
                "Total of all four = mean × 4 = " + m + " × 4 = " + 4 * m, "The three known scores add to " + a + " + " + b + " + " + c + " = " + (a + b + c), "Fourth score = " + 4 * m + " − " + (a + b + c) + " = " + x); });
        GENS.add(() -> { List<Integer> v = new ArrayList<>(); while (v.size() < 6) { int k = R(2, 30); if (!v.contains(k)) v.add(k); }
            List<Integer> s = new ArrayList<>(v); s.sort(Integer::compare); double md = (s.get(2) + s.get(3)) / 2.0;
            return item("What is the median of this data set: " + list(v) + "?", md, N(md),
                "Put the values in order: " + list(s), "There are 6 values, so the two middle ones are " + s.get(2) + " and " + s.get(3), "Halfway between them: (" + s.get(2) + " + " + s.get(3) + ") ÷ 2 = " + N(md)); });
        GENS.add(() -> { List<Integer> v = new ArrayList<>(); while (v.size() < 8) { int k = R(1, 30); if (!v.contains(k)) v.add(k); } v.sort(Integer::compare);
            double q1 = (v.get(1) + v.get(2)) / 2.0, q3 = (v.get(5) + v.get(6)) / 2.0;
            return item("The interquartile range is the difference between the upper and lower quartiles. For the data set " + list(v) + ", what is the interquartile range?", q3 - q1, N(q3 - q1),
                "Lower half: " + list(v.subList(0, 4)) + " → Q1 = (" + v.get(1) + " + " + v.get(2) + ") ÷ 2 = " + N(q1), "Upper half: " + list(v.subList(4, 8)) + " → Q3 = (" + v.get(5) + " + " + v.get(6) + ") ÷ 2 = " + N(q3), "IQR = Q3 − Q1 = " + N(q3) + " − " + N(q1) + " = " + N(q3 - q1)); });
        GENS.add(() -> { String[] ev = {"a number greater than four", "a number less than three", "an even number", "a multiple of three", "a prime number", "a number greater than one"};
            int[][] ls = {{5, 6}, {1, 2}, {2, 4, 6}, {3, 6}, {2, 3, 5}, {2, 3, 4, 5, 6}}; int i = R(0, 5), k = ls[i].length;
            StringBuilder fav = new StringBuilder(); for (int x : ls[i]) { if (fav.length() > 0) fav.append(", "); fav.append(x); }
            return item("A standard number cube has faces numbered one through six. If you roll it once, what is the probability of rolling " + ev[i] + "? Give your answer as a fraction in simplest form.", k / 6.0, fr(k, 6),
                "Favorable outcomes: " + fav + " → " + k + " of them", "Possible outcomes: 6", k + "/6 = " + fr(k, 6)); });
        GENS.add(() -> { int r = R(2, 8), b = R(2, 8), g = R(1, 6), t = r + b + g, which = R(0, 2), k = which == 0 ? r : which == 1 ? b : g; String c = which == 0 ? "red" : which == 1 ? "blue" : "green";
            String pr = fr(k, t);
            return item("A bag holds " + r + " red marbles, " + b + " blue marbles, and " + g + " green marble" + (g > 1 ? "s" : "") + ". If one marble is drawn at random, what is the probability that it is " + c + "? Give your answer as a fraction in simplest form.", (double) k / t, pr,
                "Total marbles: " + r + " + " + b + " + " + g + " = " + t, Fmt.cap(c) + " marbles: " + k, "Probability = " + k + "/" + t + (pr.equals(k + "/" + t) ? "" : " = " + pr)); });
        GENS.add(() -> { int n = pickI(4, 5, 6, 8, 10), k = R(1, n - 1); String pr = fr(n - k, n);
            return item("A spinner is divided into " + n + " equal sections, and " + k + " of them are red. What is the probability that the spinner does not land on red? Give your answer as a fraction in simplest form.", (double) (n - k) / n, pr,
                "Sections that are not red: " + n + " − " + k + " = " + (n - k), "Probability = " + (n - k) + "/" + n + (pr.equals((n - k) + "/" + n) ? "" : " = " + pr)); });
        GENS.add(() -> { int a = R(2, 5), b = R(2, 6), c = R(2, 4);
            return item("A deli offers " + a + " kinds of bread, " + b + " kinds of meat, and " + c + " kinds of cheese. How many different sandwiches can be made using one bread, one meat, and one cheese?", a * b * c, String.valueOf(a * b * c),
                "Counting principle: multiply the number of choices for each part", a + " × " + b + " × " + c + " = " + a * b * c); });
        GENS.add(() -> { int n = R(2, 5), o = 1 << n; StringBuilder m = new StringBuilder(); for (int i = 0; i < n; i++) { if (i > 0) m.append(" × "); m.append(2); }
            return item("A coin is flipped " + n + " times in a row. Using the counting principle, how many different outcomes are possible?", o, String.valueOf(o),
                "Each flip has 2 outcomes: heads or tails", "Multiply for each flip: " + m + " = " + o); });
        GENS.add(() -> { int p = pickI(20, 40, 50, 60, 80), d = pickI(10, 20, 25, 30, 40, 50); double off = clean(p * d / 100.0), s = clean(p - off);
            return item("A video game that normally costs " + p + " dollars is on sale for " + d + " percent off. What is the sale price in dollars?", s, "$" + N(s),
                "Discount: " + d + "% of " + p + " = " + N(off), "Sale price: " + p + " − " + N(off) + " = " + N(s)); });
        GENS.add(() -> { int a, b; do { a = R(1, 5); b = R(2, 7); } while (a == b || gcd(a, b) != 1); int k = R(2, 8), t = (a + b) * k;
            return item("The ratio of boys to girls in a club is " + a + " to " + b + ". If there are " + t + " students in the club, how many of them are girls?", b * k, String.valueOf(b * k),
                "Total parts: " + a + " + " + b + " = " + (a + b), "Each part: " + t + " ÷ " + (a + b) + " = " + k + " students", "Girls: " + b + " × " + k + " = " + b * k); });
        GENS.add(() -> { int x = R(-6, 6), y = R(-6, 6); if (x == 0) x = 3; if (y == 0) y = -2;
            return item("On the coordinate plane, start at the point " + neg(x) + " comma " + neg(y) + ". Reflect it across the x-axis. What is the y-coordinate of the new point?", -y, N(-y),
                "Reflecting across the x-axis keeps x the same and changes the sign of y", "(" + N(x) + ", " + N(y) + ") → (" + N(x) + ", " + N(-y) + ")", "The new y-coordinate is " + N(-y)); });
    }

    public static QrItem make() { return GENS.get(R(0, GENS.size() - 1)).get(); }
}
