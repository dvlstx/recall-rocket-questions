package com.recallrocket.app.core;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads typed answers and decides whether they count. */
public final class Checker {
    private Checker() {}

    public enum Result { RIGHT, WRONG, NEED_NUMBER, NEED_FRACTION, EMPTY }

    private static final Pattern MIXED = Pattern.compile("^(-?)(\\d+) (\\d+)\\s?/\\s?(\\d+)$");
    private static final Pattern FRAC = Pattern.compile("^(-?\\d*\\.?\\d+)\\s?/\\s?(-?\\d*\\.?\\d+)$");
    private static final Pattern NUM = Pattern.compile("^-?(\\d+\\.?\\d*|\\.\\d+)$");

    /** Understands 12, -6, 2.5, 3/4, 1 1/2, $2.50, 75%, x = 5, 48 cm². Returns NaN when it can't read a number. */
    public static double parseNum(String raw) {
        String s = raw.trim().toLowerCase(Locale.US)
            .replace('−', '-').replace('–', '-').replace('—', '-')
            .replace("$", "").replace(",", "")
            .replaceAll("[%°²³]", " ");
        s = s.replaceAll("^[a-z]\\s*=\\s*", "").replaceAll("[a-z]+", " ").replaceAll("\\s+", " ").trim();
        Matcher m = MIXED.matcher(s);
        if (m.matches()) return (m.group(1).isEmpty() ? 1 : -1) * (Double.parseDouble(m.group(2)) + Double.parseDouble(m.group(3)) / Double.parseDouble(m.group(4)));
        m = FRAC.matcher(s);
        if (m.matches()) { double d = Double.parseDouble(m.group(2)); return d == 0 ? Double.NaN : Double.parseDouble(m.group(1)) / d; }
        if (NUM.matcher(s).matches()) return Double.parseDouble(s);
        return Double.NaN;
    }

    public static Result check(Question q, String raw) {
        String r = raw == null ? "" : raw.trim();
        if (r.isEmpty()) return Result.EMPTY;
        if ("num".equals(q.kind)) {
            double v = parseNum(r);
            if (Double.isNaN(v)) return Result.NEED_NUMBER;
            if (q.needFrac && !r.contains("/")) return Result.NEED_FRACTION;
            return Math.abs(v - q.ans) < 1e-6 ? Result.RIGHT : Result.WRONG;
        }
        return words(r).equals(words(q.text)) ? Result.RIGHT : Result.WRONG;
    }

    static String words(String s) { return s.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", " ").trim(); }

    /* ---------- Quick Recall answers: forgiving about spelling and extra words ---------- */
    private static final Pattern GENERIC = Pattern.compile("\\b(river|mountains|mountain|ocean|sea|islands|island|empire|kingdom|theatre|theater|museum|law|sentence|clause|property|colors|color|family|system|variable|telescope|change|mixture|branch|the|a|an|of)\\b");

    public static String qn(String s) {
        String t = Normalizer.normalize(s.toLowerCase(Locale.US), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return t.replace("&", " and ").replaceAll("['’]", "").replaceAll("[^a-z0-9 ]+", " ").replaceAll("\\s+", " ").trim();
    }

    static String qg(String s) { return GENERIC.matcher(s).replaceAll(" ").replaceAll("\\s+", " ").trim(); }

    public static int lev(String a, String b) {
        if (Math.abs(a.length() - b.length()) > 2) return 9;
        int[] prev = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int[] cur = new int[b.length() + 1];
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++)
                cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            prev = cur;
        }
        return prev[b.length()];
    }

    /** Checks a typed Quick Recall answer against the accepted answers. */
    public static boolean qr(QrItem q, String raw) {
        if (q.gen) { double v = parseNum(raw); return !Double.isNaN(v) && Math.abs(v - q.num) < 1e-6; }
        String u = qn(raw);
        if (u.isEmpty()) return false;
        if (q.strict) return u.equals(qn(q.ans));
        String ug = qg(u);
        List<String> ut = java.util.Arrays.asList(u.split(" "));
        for (String a0 : q.acc) {
            String a = qn(a0), ag = qg(a);
            int tol = a.length() >= 8 ? 2 : a.length() >= 5 ? 1 : 0;
            if (u.equals(a) || (!ug.isEmpty() && ug.equals(ag))) return true;
            boolean keyOK = true;
            for (String w : a.split(" ")) if ((w.length() <= 2 || w.matches(".*\\d.*")) && !ut.contains(w)) { keyOK = false; break; }
            if (keyOK && (lev(u, a) <= tol || (ag.length() >= 5 && !ug.isEmpty() && lev(ug, ag) <= (ag.length() >= 8 ? 2 : 1)))) return true;
        }
        return false;
    }
}
