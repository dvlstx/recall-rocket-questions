package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Everything the app remembers between launches. Saved as one JSON file. */
public final class Progress {
    public static final class TopicStat { public int a, c; public List<Integer> last = new ArrayList<>(); }
    public static final class Miss { public String id; public Question q; public long t; }
    public static final class QrMiss { public String id; public QrItem q; }
    public static final class UserDeck { public String id, name, text; public boolean typed; }

    public int xp, ans, ok;
    public final Map<String, int[]> days = new TreeMap<>();
    public final Map<String, Integer> cards = new LinkedHashMap<>();
    public final Map<String, TopicStat> topics = new LinkedHashMap<>();
    public final Map<String, Integer> best = new LinkedHashMap<>();
    public final List<Miss> miss = new ArrayList<>();
    public final List<UserDeck> decks = new ArrayList<>();
    public boolean sound = true;
    public int sprint = 60, goal = 30;

    /* Quick Recall */
    public final Map<String, int[]> qh = new LinkedHashMap<>();
    public final List<QrMiss> qmiss = new ArrayList<>();
    public int tu, tuc, bon, bonc;
    public double qSpeed = 3;
    public int qAns = 12;
    public boolean qBonus = true, qVoice = true;

    /* Weekly question feed */
    public String feedUrl = "";
    public long feedChecked;
    public final List<String> packs = new ArrayList<>();
    public String feedStatus = "";

    public static String today() { return dayKey(Calendar.getInstance()); }
    public static String dayKey(Calendar c) { return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)); }

    public int[] day(String key) { int[] d = days.get(key); if (d == null) { d = new int[2]; days.put(key, d); } return d; }

    public int todayRight() { int[] d = days.get(today()); return d == null ? 0 : d[1]; }

    public int streak() {
        Calendar c = Calendar.getInstance();
        if (!on(c)) c.add(Calendar.DAY_OF_MONTH, -1);
        int n = 0;
        while (on(c)) { n++; c.add(Calendar.DAY_OF_MONTH, -1); }
        return n;
    }
    private boolean on(Calendar c) { int[] d = days.get(dayKey(c)); return d != null && d[0] >= 10; }

    private static final int[] RANK_XP = {0, 300, 1000, 2500, 5000, 9000, 15000};
    private static final String[] RANK_NAME = {"Cadet", "Pilot", "Navigator", "Commander", "Astronaut", "Star Captain", "Galaxy Legend"};
    public String rank() { String r = RANK_NAME[0]; for (int i = 0; i < RANK_XP.length; i++) if (xp >= RANK_XP[i]) r = RANK_NAME[i]; return r; }
    public int accuracy() { return ans == 0 ? 0 : Math.round(ok * 100f / ans); }

    public int box(String key) { Integer b = cards.get(key); return b == null ? 0 : b; }

    /** Records one answer: XP, daily count, topic accuracy, card strength, and the mistakes list. */
    public void record(Question q, boolean right) {
        ans++;
        if (right) { ok++; xp += 10; }
        int[] d = day(today()); d[0]++; if (right) d[1]++;
        String tk = q.sid + ":" + q.topic;
        TopicStat t = topics.get(tk);
        if (t == null) { t = new TopicStat(); topics.put(tk, t); }
        t.a++; if (right) t.c++;
        t.last.add(right ? 1 : 0);
        while (t.last.size() > 20) t.last.remove(0);
        if (!q.key.isEmpty()) { int b = box(q.key); cards.put(q.key, right ? Math.min(5, b + 1) : Math.max(0, b - 2)); }
        if (right && !q.fixId.isEmpty()) removeMiss(q.fixId);
        if (!right) addMiss(q);
    }

    public void addMiss(Question q) {
        String id = q.missId();
        removeMiss(id);
        Question c = Question.fromJson(q.toJson());
        c.fixId = "";
        Miss m = new Miss(); m.id = id; m.q = c; m.t = System.currentTimeMillis();
        miss.add(0, m);
        while (miss.size() > 150) miss.remove(miss.size() - 1);
    }

    public void removeMiss(String id) { for (Iterator<Miss> it = miss.iterator(); it.hasNext(); ) if (it.next().id.equals(id)) it.remove(); }

    /* ---------- Quick Recall scoring ---------- */
    public void qrScore(QrItem q, boolean right, boolean bonus, boolean undo) {
        int k = undo ? -1 : 1;
        int[] d = day(today());
        if (!undo) d[0]++;
        if (right) { d[1] += k; xp += 10 * k; }
        if (bonus) { if (!undo) bon++; if (right) bonc += k; }
        else {
            if (!undo) tu++;
            if (!q.gen) { int[] r = qh.get(q.id); if (r == null) { r = new int[2]; qh.put(q.id, r); } if (!undo) r[0]++; if (right) r[1] += k; }
            if (right) tuc += k;
        }
        if (right) removeQrMiss(q.id); else addQrMiss(q);
    }
    /** "I was right, count it": turns an already scored miss into a right answer without counting it twice. */
    public void qrOverride(QrItem q, boolean bonus) {
        day(today())[1]++;
        xp += 10;
        if (bonus) bonc++;
        else { tuc++; if (!q.gen) { int[] r = qh.get(q.id); if (r != null) r[1]++; } }
        removeQrMiss(q.id);
    }
    public void addQrMiss(QrItem q) {
        removeQrMiss(q.id);
        QrMiss m = new QrMiss(); m.id = q.id; m.q = q;
        qmiss.add(0, m);
        while (qmiss.size() > 80) qmiss.remove(qmiss.size() - 1);
    }
    public void removeQrMiss(String id) { for (Iterator<QrMiss> it = qmiss.iterator(); it.hasNext(); ) if (it.next().id.equals(id)) it.remove(); }

    public void resetKeepSettings() {
        xp = ans = ok = 0; days.clear(); cards.clear(); topics.clear(); best.clear(); miss.clear();
        qh.clear(); qmiss.clear(); tu = tuc = bon = bonc = 0;
    }

    /* ---------- saving ---------- */
    private static List<Object> ints(int[] a) { List<Object> l = new ArrayList<>(); for (int v : a) l.add((double) v); return l; }
    private static int[] ints(Object o, int n) { List<Object> l = Json.arr(o); int[] a = new int[n]; for (int i = 0; i < n && i < l.size(); i++) a[i] = Json.integer(l.get(i), 0); return a; }

    public String toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("v", 1.0); m.put("xp", (double) xp); m.put("ans", (double) ans); m.put("ok", (double) ok);
        while (days.size() > 120) days.remove(((TreeMap<String, int[]>) days).firstKey());
        Map<String, Object> dd = new LinkedHashMap<>(); for (Map.Entry<String, int[]> e : days.entrySet()) dd.put(e.getKey(), ints(e.getValue())); m.put("days", dd);
        Map<String, Object> cc = new LinkedHashMap<>(); for (Map.Entry<String, Integer> e : cards.entrySet()) cc.put(e.getKey(), (double) e.getValue()); m.put("cards", cc);
        Map<String, Object> tt = new LinkedHashMap<>();
        for (Map.Entry<String, TopicStat> e : topics.entrySet()) {
            Map<String, Object> x = new LinkedHashMap<>(); x.put("a", (double) e.getValue().a); x.put("c", (double) e.getValue().c);
            List<Object> l = new ArrayList<>(); for (int v : e.getValue().last) l.add((double) v); x.put("last", l);
            tt.put(e.getKey(), x);
        }
        m.put("topics", tt);
        Map<String, Object> bb = new LinkedHashMap<>(); for (Map.Entry<String, Integer> e : best.entrySet()) bb.put(e.getKey(), (double) e.getValue()); m.put("best", bb);
        List<Object> ms = new ArrayList<>(); for (Miss x : miss) { Map<String, Object> e = new LinkedHashMap<>(); e.put("id", x.id); e.put("t", (double) x.t); e.put("q", x.q.toJson()); ms.add(e); } m.put("miss", ms);
        List<Object> ud = new ArrayList<>(); for (UserDeck u : decks) { Map<String, Object> e = new LinkedHashMap<>(); e.put("id", u.id); e.put("name", u.name); e.put("text", u.text); e.put("typed", u.typed); ud.add(e); } m.put("decks", ud);
        Map<String, Object> set = new LinkedHashMap<>(); set.put("sound", sound); set.put("sprint", (double) sprint); set.put("goal", (double) goal); m.put("set", set);
        Map<String, Object> qr = new LinkedHashMap<>();
        Map<String, Object> qhh = new LinkedHashMap<>(); for (Map.Entry<String, int[]> e : qh.entrySet()) qhh.put(e.getKey(), ints(e.getValue())); qr.put("h", qhh);
        List<Object> qm = new ArrayList<>(); for (QrMiss x : qmiss) qm.add(x.q.toJson()); qr.put("miss", qm);
        qr.put("tu", (double) tu); qr.put("tuc", (double) tuc); qr.put("bon", (double) bon); qr.put("bonc", (double) bonc);
        qr.put("speed", qSpeed); qr.put("ans", (double) qAns); qr.put("bonus", qBonus); qr.put("voice", qVoice);
        m.put("qr", qr);
        Map<String, Object> feed = new LinkedHashMap<>(); feed.put("url", feedUrl); feed.put("checked", (double) feedChecked); feed.put("packs", new ArrayList<Object>(packs)); feed.put("status", feedStatus);
        m.put("feed", feed);
        return Json.write(m);
    }

    public static Progress fromJson(String text) {
        Progress p = new Progress();
        if (text == null || text.trim().isEmpty()) return p;
        Map<String, Object> m;
        try { m = Json.obj(Json.parse(text)); } catch (RuntimeException e) { return p; }
        p.xp = Json.integer(m.get("xp"), 0); p.ans = Json.integer(m.get("ans"), 0); p.ok = Json.integer(m.get("ok"), 0);
        for (Map.Entry<String, Object> e : Json.obj(m.get("days")).entrySet()) p.days.put(e.getKey(), ints(e.getValue(), 2));
        for (Map.Entry<String, Object> e : Json.obj(m.get("cards")).entrySet()) p.cards.put(e.getKey(), Json.integer(e.getValue(), 0));
        for (Map.Entry<String, Object> e : Json.obj(m.get("topics")).entrySet()) {
            Map<String, Object> x = Json.obj(e.getValue()); TopicStat t = new TopicStat();
            t.a = Json.integer(x.get("a"), 0); t.c = Json.integer(x.get("c"), 0);
            for (Object v : Json.arr(x.get("last"))) t.last.add(Json.integer(v, 0));
            p.topics.put(e.getKey(), t);
        }
        for (Map.Entry<String, Object> e : Json.obj(m.get("best")).entrySet()) p.best.put(e.getKey(), Json.integer(e.getValue(), 0));
        for (Object o : Json.arr(m.get("miss"))) { Map<String, Object> e = Json.obj(o); Miss x = new Miss(); x.id = Json.str(e.get("id"), ""); x.t = (long) Json.num(e.get("t"), 0); x.q = Question.fromJson(e.get("q")); p.miss.add(x); }
        for (Object o : Json.arr(m.get("decks"))) { Map<String, Object> e = Json.obj(o); UserDeck u = new UserDeck(); u.id = Json.str(e.get("id"), "u"); u.name = Json.str(e.get("name"), "My deck"); u.text = Json.str(e.get("text"), ""); u.typed = Json.bool(e.get("typed"), false); p.decks.add(u); }
        Map<String, Object> set = Json.obj(m.get("set"));
        p.sound = Json.bool(set.get("sound"), true); p.sprint = Json.integer(set.get("sprint"), 60); p.goal = Json.integer(set.get("goal"), 30);
        Map<String, Object> qr = Json.obj(m.get("qr"));
        for (Map.Entry<String, Object> e : Json.obj(qr.get("h")).entrySet()) p.qh.put(e.getKey(), ints(e.getValue(), 2));
        for (Object o : Json.arr(qr.get("miss"))) { QrMiss x = new QrMiss(); x.q = QrItem.fromJson(o); x.id = x.q.id; p.qmiss.add(x); }
        p.tu = Json.integer(qr.get("tu"), 0); p.tuc = Json.integer(qr.get("tuc"), 0); p.bon = Json.integer(qr.get("bon"), 0); p.bonc = Json.integer(qr.get("bonc"), 0);
        p.qSpeed = Json.num(qr.get("speed"), 3); p.qAns = Json.integer(qr.get("ans"), 12); p.qBonus = Json.bool(qr.get("bonus"), true); p.qVoice = Json.bool(qr.get("voice"), true);
        Map<String, Object> feed = Json.obj(m.get("feed"));
        p.feedUrl = Json.str(feed.get("url"), ""); p.feedChecked = (long) Json.num(feed.get("checked"), 0); p.feedStatus = Json.str(feed.get("status"), "");
        for (Object o : Json.arr(feed.get("packs"))) p.packs.add(Json.str(o, ""));
        return p;
    }
}
