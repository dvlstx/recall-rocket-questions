package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** All subjects, decks and Quick Recall toss-ups, plus the logic that picks the next question. */
public final class Content {
    public static final String[] ORDER = {"math", "sci", "ss", "ela", "geo", "mine"};

    public static final class Subject {
        public final String id, name, blurb; public final int color;
        Subject(String id, String name, int color, String blurb) { this.id = id; this.name = name; this.color = color; this.blurb = blurb; }
    }
    public static final class QrCat {
        public final String id, name, desc; public final int color;
        QrCat(String id, String name, int color, String desc) { this.id = id; this.name = name; this.color = color; this.desc = desc; }
    }
    public static final class Topic {
        public String sid, id, name, desc;
        public MathGen.Topic gen;
        public Deck deck;
    }

    public final Map<String, Subject> subjects = new LinkedHashMap<>();
    public final Map<String, List<Deck>> decks = new LinkedHashMap<>();
    public final List<QrCat> qrCats = new ArrayList<>();
    public final Map<String, List<QrItem>> qr = new LinkedHashMap<>();
    private final LinkedList<String> recent = new LinkedList<>();

    public Content() {
        add(new Subject("math", "Math", 0xFFFF9A4D, "Every miss comes with step-by-step help. Topics follow the 6th-grade Kentucky math standards."));
        add(new Subject("sci", "Science", 0xFF3DDC97, "Matter, forces, ecosystems, space, and Earth's systems."));
        add(new Subject("ss", "Social Studies", 0xFFFFD043, "River valley civilizations to classical empires (3500 BCE–600 CE), plus government and economics."));
        add(new Subject("ela", "Words & Reading", 0xFFFF86BD, "Greek and Latin roots, prefixes and suffixes, literary terms, and grammar."));
        add(new Subject("geo", "Geography", 0xFF6CC4FF, "Continents, oceans, map skills, and all 50 state capitals."));
        add(new Subject("mine", "My Decks", 0xFFB69CFF, "Paste any list from class (spelling words, vocab, notes) and practice it like the rest."));
        for (String s : ORDER) decks.put(s, new ArrayList<>());
        qrCats.add(new QrCat("sci", "Science", 0xFF3DDC97, "Life science, matter, forces, energy, Earth, space, scientists, health"));
        qrCats.add(new QrCat("ss", "Social Studies", 0xFFFFD043, "Geography, ancient civilizations, explorers, Native Americans, colonies, the Revolution, the Constitution, economics"));
        qrCats.add(new QrCat("la", "Language Arts", 0xFFFF86BD, "Newbery winners, classic novels, poets, plays, short stories, tall tales, grammar, spelling"));
        qrCats.add(new QrCat("ah", "Arts & Humanities", 0xFF58B9FF, "Artists, architecture, composers, instruments, dance, mythology, holidays, musicals"));
        qrCats.add(new QrCat("math", "Math", 0xFFFF9A4D, "Word problems made fresh each time, with worked steps, plus math vocabulary"));
        for (QrCat c : qrCats) qr.put(c.id, new ArrayList<>());
    }
    private void add(Subject s) { subjects.put(s.id, s); }

    public QrCat qrCat(String id) { for (QrCat c : qrCats) if (c.id.equals(id)) return c; return qrCats.get(0); }

    /** Loads the built-in content file (assets/content.json). */
    public void loadBuiltIn(String json) {
        Map<String, Object> root = Json.obj(Json.parse(json));
        Map<String, Object> dk = Json.obj(root.get("decks"));
        for (Map.Entry<String, Object> e : dk.entrySet())
            for (Object d : Json.arr(e.getValue())) list(e.getKey()).add(Deck.fromJson(Json.obj(d), e.getKey(), "builtin"));
        Map<String, Object> items = Json.obj(Json.obj(root.get("qr")).get("items"));
        for (Map.Entry<String, Object> e : items.entrySet()) {
            int i = 0;
            for (Object o : Json.arr(e.getValue())) {
                QrItem q = QrItem.fromJson(o);
                q.cat = e.getKey();
                q.id = e.getKey() + ":" + i++;
                qrList(q.cat).add(q);
            }
        }
    }

    private List<Deck> list(String sid) { List<Deck> l = decks.get(sid); if (l == null) { l = new ArrayList<>(); decks.put(sid, l); } return l; }
    private List<QrItem> qrList(String cat) { List<QrItem> l = qr.get(cat); if (l == null) { l = new ArrayList<>(); qr.put(cat, l); } return l; }

    /**
     * Adds one downloaded pack. Pack format:
     * {"id":"2026-12-14","title":"...","qr":[{"cat":"sci","text":"...","ans":"...","accept":["..."],"why":""}],
     *  "decks":[{"subject":"sci","id":"...","name":"...","items":"term | definition\n..."}]}
     * Returns {toss-ups added, cards added}.
     */
    public int[] applyPack(String json) {
        Map<String, Object> p = Json.obj(Json.parse(json));
        String pid = safeId(Json.str(p.get("id"), "pack"));
        int nq = 0, nc = 0, i = 0;
        for (Object o : Json.arr(p.get("qr"))) {
            QrItem q = QrItem.fromJson(o);
            i++;
            if (!qr.containsKey(q.cat) || q.text.length() < 20 || q.text.length() > 900 || q.ans.isEmpty()) continue;
            q.id = "f:" + pid + ":" + i;
            q.gen = false;
            if (findQr(q.id) != null) continue;
            qrList(q.cat).add(q);
            nq++;
        }
        for (Object o : Json.arr(p.get("decks"))) {
            Map<String, Object> m = Json.obj(o);
            String sid = Json.str(m.get("subject"), "");
            if (!decks.containsKey(sid) || sid.equals("mine")) continue;
            Deck d = Deck.fromJson(m, sid, "feed");
            d.id = "f-" + pid + "-" + safeId(d.id);
            if (d.cards.size() < 2) continue;
            boolean dup = false;
            for (Deck x : list(sid)) if (x.id.equals(d.id)) dup = true;
            if (dup) continue;
            list(sid).add(d);
            nc += d.cards.size();
        }
        return new int[]{nq, nc};
    }

    public static String safeId(String s) { String t = s.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", ""); return t.isEmpty() ? "x" : t; }

    private QrItem findQr(String id) { for (List<QrItem> l : qr.values()) for (QrItem q : l) if (q.id.equals(id)) return q; return null; }

    public int qrCount() { int n = 0; for (List<QrItem> l : qr.values()) n += l.size(); return n; }

    /* ---------- topics ---------- */
    public List<Topic> topicsOf(String sid, Progress p) {
        List<Topic> out = new ArrayList<>();
        if (sid.equals("math")) for (MathGen.Topic g : MathGen.TOPICS) { Topic t = new Topic(); t.sid = sid; t.id = g.id; t.name = g.name; t.desc = g.desc + " · step-by-step help"; t.gen = g; out.add(t); }
        if (sid.equals("mine")) {
            for (Progress.UserDeck u : p.decks) {
                Deck d = Deck.user(u.id, u.name, u.text, u.typed);
                if (d.cards.size() < 2) continue;
                out.add(deckTopic(sid, d));
            }
            return out;
        }
        for (Deck d : list(sid)) out.add(deckTopic(sid, d));
        return out;
    }
    private static Topic deckTopic(String sid, Deck d) {
        Topic t = new Topic(); t.sid = sid; t.id = d.id; t.name = d.name;
        t.desc = d.desc + ("feed".equals(d.source) ? " · new this week" : "");
        t.deck = d; return t;
    }
    public Topic find(String sid, String tid, Progress p) { for (Topic t : topicsOf(sid, p)) if (t.id.equals(tid)) return t; return null; }

    public static String cardKey(String sid, Deck d, Deck.Card c) { return sid + ":" + d.id + ":" + c.i; }

    public double mastery(Topic t, Progress p) {
        if (t.gen != null) {
            Progress.TopicStat s = p.topics.get(t.sid + ":" + t.id);
            if (s == null || s.last.isEmpty()) return 0;
            int sum = 0; for (int v : s.last) sum += v;
            return sum / 20.0;
        }
        if (t.deck.cards.isEmpty()) return 0;
        double s = 0;
        for (Deck.Card c : t.deck.cards) s += Math.min(p.box(cardKey(t.sid, t.deck, c)), 4) / 4.0;
        return s / t.deck.cards.size();
    }
    public double subjMastery(String sid, Progress p) {
        List<Topic> ts = topicsOf(sid, p);
        if (ts.isEmpty()) return 0;
        double s = 0; for (Topic t : ts) s += mastery(t, p);
        return s / ts.size();
    }

    /* ---------- building questions ---------- */
    public Question makeQ(Topic t, Progress p) {
        if (t.gen != null) return t.gen.gen();
        return deckQ(t.sid, t.deck, pickCard(t.sid, t.deck, p));
    }

    public Deck.Card pickCard(String sid, Deck d, Progress p) {
        double[] w = new double[d.cards.size()];
        double tot = 0;
        int[] weights = {8, 5, 3, 2, 1, 1};
        for (int i = 0; i < w.length; i++) {
            String k = cardKey(sid, d, d.cards.get(i));
            w[i] = recent.contains(k) ? .02 : weights[Math.min(5, p.box(k))];
            tot += w[i];
        }
        double r = Rand.rnd() * tot;
        int i = 0;
        for (; i < w.length - 1; i++) { r -= w[i]; if (r <= 0) break; }
        Deck.Card c = d.cards.get(i);
        recent.add(cardKey(sid, d, c));
        while (recent.size() > Math.min(5, d.cards.size() - 1)) recent.removeFirst();
        return c;
    }

    public Question deckQ(String sid, Deck d, Deck.Card c) {
        Question q;
        if (d.typed) {
            q = new Question();
            q.kind = "text"; q.lead = "Type the word"; q.prompt = c.b; q.text = c.a; q.show = c.a; q.isLong = c.b.length() > 30;
        } else if (c.qa) {
            List<String> wrong;
            if (c.wrong != null) wrong = c.wrong;
            else { wrong = new ArrayList<>(); for (Deck.Card o : d.cards) if (o != c && o.wrong == null && !o.b.equals(c.b)) wrong.add(o.b); wrong = Rand.shuffle(wrong); }
            q = Question.mc(c.a, c.b, wrong);
            q.lead = d.qal;
        } else {
            String dir = d.ask;
            if (Rand.chance(d.rev)) dir = dir.equals("t") ? "d" : "t";
            List<String> pool = new ArrayList<>();
            for (Deck.Card o : d.cards) {
                if (o.qa || o == c || o.a.equals(c.a) || o.b.equals(c.b) || (!c.g.isEmpty() && o.g.equals(c.g))) continue;
                pool.add(dir.equals("t") ? o.a : o.b);
            }
            pool = Rand.shuffle(pool);
            if (dir.equals("t")) { q = Question.mc(d.pt.replace("{d}", c.b), c.a, pool); q.lead = d.ptl; }
            else { q = Question.mc(d.pd.replace("{t}", c.a), c.b, pool); q.lead = d.pdl; }
        }
        q.sid = sid; q.topic = d.id; q.key = cardKey(sid, d, c); q.ex = c.ex;
        if (!q.isLong) q.isLong = q.prompt.length() > 30;
        if (sid.equals("math")) { q.steps.add("**" + c.a + "**: " + c.b); if (!c.ex.isEmpty()) q.steps.add("Example: " + c.ex); }
        return q;
    }

    /** Picks a topic for the mixed daily mission, favoring weaker topics. */
    public Topic weightedTopic(Progress p) {
        boolean mine = !topicsOf("mine", p).isEmpty();
        String[] subs = {"math", "sci", "ss", "ela", "geo", "mine"};
        double[] w = {4, 2, 2, 2, 1, mine ? 1.5 : 0};
        double tot = 0; for (double x : w) tot += x;
        double r = Rand.rnd() * tot;
        String sid = "math";
        for (int i = 0; i < subs.length; i++) { r -= w[i]; if (r <= 0) { sid = subs[i]; break; } }
        List<Topic> ts = topicsOf(sid, p);
        if (ts.isEmpty()) ts = topicsOf("math", p);
        double[] tw = new double[ts.size()]; double tt = 0;
        for (int i = 0; i < ts.size(); i++) { tw[i] = 1.25 - mastery(ts.get(i), p); tt += tw[i]; }
        double x = Rand.rnd() * tt;
        for (int i = 0; i < ts.size(); i++) { x -= tw[i]; if (x <= 0) return ts.get(i); }
        return ts.get(ts.size() - 1);
    }

    /* ---------- Quick Recall ---------- */
    private List<QrItem> order(List<QrItem> pool, Progress p) {
        List<Object[]> sc = new ArrayList<>();
        for (QrItem it : pool) {
            int[] r = p.qh.get(it.id);
            double s = (r != null ? r[0] * 2 - (r[0] > r[1] ? 3 : 0) : -2) + Rand.rnd() * 2.5;
            sc.add(new Object[]{s, it});
        }
        sc.sort((a, b) -> Double.compare((Double) a[0], (Double) b[0]));
        List<QrItem> out = new ArrayList<>();
        for (Object[] o : sc) out.add((QrItem) o[1]);
        return out;
    }

    /** A round of toss-ups: unheard and missed ones first. "all" rotates through the categories like a match. */
    public List<QrItem> qrPick(String cat, int n, Progress p) {
        List<QrItem> out = new ArrayList<>();
        if (cat.equals("all")) {
            List<String> cats = new ArrayList<>(); for (QrCat c : qrCats) cats.add(c.id);
            cats = Rand.shuffle(cats);
            Map<String, LinkedList<QrItem>> lists = new LinkedHashMap<>();
            for (String c : cats) lists.put(c, new LinkedList<>(order(qrList(c), p)));
            for (int i = 0; i < n; i++) {
                String c = cats.get(i % cats.size());
                LinkedList<QrItem> l = lists.get(c);
                out.add(c.equals("math") && Rand.chance(.65) || l.isEmpty() ? QrMath.make() : l.removeFirst());
            }
            return out;
        }
        if (cat.equals("math")) {
            LinkedList<QrItem> w = new LinkedList<>(order(qrList("math"), p));
            for (int i = 0; i < n; i++) out.add(Rand.chance(.7) || w.isEmpty() ? QrMath.make() : w.removeFirst());
            return out;
        }
        List<QrItem> o = order(qrList(cat), p);
        return new ArrayList<>(o.subList(0, Math.min(n, o.size())));
    }

    public QrItem qrBonus(Set<String> used) {
        if (Rand.chance(.15)) return QrMath.make();
        List<QrItem> all = new ArrayList<>();
        for (List<QrItem> l : qr.values()) for (QrItem q : l) if (!used.contains(q.id)) all.add(q);
        if (all.isEmpty()) for (List<QrItem> l : qr.values()) all.addAll(l);
        QrItem b = Rand.pick(all);
        used.add(b.id);
        return b;
    }

    /** {written toss-ups, heard, percent correct} */
    public int[] qrStats(String cat, Progress p) {
        List<QrItem> items = new ArrayList<>();
        if (cat.equals("all")) for (List<QrItem> l : qr.values()) items.addAll(l); else items.addAll(qrList(cat));
        int seen = 0, a = 0, c = 0;
        for (QrItem it : items) { int[] r = p.qh.get(it.id); if (r != null) { seen++; a += r[0]; c += r[1]; } }
        return new int[]{items.size(), seen, a == 0 ? 0 : Math.round(c * 100f / a)};
    }

    public static Set<String> idSet(List<QrItem> items) { Set<String> s = new HashSet<>(); for (QrItem q : items) s.add(q.id); return s; }
}
