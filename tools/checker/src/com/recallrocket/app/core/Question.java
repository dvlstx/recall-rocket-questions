package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One practice question: typed number, multiple choice, or typed word. */
public final class Question {
    public String sid = "", topic = "", key = "";
    /** num, mc, or text */
    public String kind = "num";
    public String prompt = "", lead = "", sub = "", tip = "", ex = "", show = "", text = "";
    public Figure fig;
    public double ans;
    public List<String> choices = new ArrayList<>();
    public int correct = -1;
    /** Each step is a String (may use **bold**) or a Figure. */
    public List<Object> steps = new ArrayList<>();
    public boolean needFrac, frac, neg, isLong;
    /** Set when the question came from the mistakes list. */
    public String fixId = "";

    public static Question num(String prompt, double ans, String show) {
        Question q = new Question();
        q.prompt = prompt; q.ans = ans; q.show = show;
        return q;
    }

    /** Multiple choice: removes duplicate wrong answers, keeps at most three, shuffles. */
    public static Question mc(String prompt, String right, List<String> wrong) {
        Question q = new Question();
        q.kind = "mc";
        q.prompt = prompt;
        List<String> ds = new ArrayList<>();
        for (String w : wrong) {
            if (w == null || w.equals(right) || ds.contains(w)) continue;
            ds.add(w);
            if (ds.size() == 3) break;
        }
        List<String> all = new ArrayList<>(ds);
        all.add(right);
        q.choices = Rand.shuffle(all);
        q.correct = q.choices.indexOf(right);
        q.show = right;
        return q;
    }

    public static Question mc(String prompt, String right, String... wrong) {
        List<String> w = new ArrayList<>();
        for (String s : wrong) w.add(s);
        return mc(prompt, right, w);
    }

    public Question steps(Object... st) { for (Object s : st) steps.add(s); return this; }
    public Question lead(String l) { lead = l; return this; }
    public Question sub(String s) { sub = s; return this; }
    public Question longText() { isLong = true; return this; }

    public String missId() {
        if (!fixId.isEmpty()) return fixId;
        if (!key.isEmpty()) return key;
        return sid + ":" + topic + ":" + prompt + "|" + sub;
    }

    /** A copy with the multiple-choice order shuffled again (used when a question is replayed). */
    public Question replay() {
        Question q = fromJson(toJson());
        if ("mc".equals(q.kind) && q.correct >= 0) {
            String right = q.choices.get(q.correct);
            q.choices = Rand.shuffle(q.choices);
            q.correct = q.choices.indexOf(right);
        }
        return q;
    }

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sid", sid); m.put("topic", topic); m.put("key", key); m.put("kind", kind);
        m.put("prompt", prompt); m.put("lead", lead); m.put("sub", sub); m.put("tip", tip);
        m.put("ex", ex); m.put("show", show); m.put("text", text); m.put("ans", ans);
        m.put("choices", new ArrayList<Object>(choices)); m.put("correct", (double) correct);
        List<Object> st = new ArrayList<>();
        for (Object s : steps) {
            Map<String, Object> e = new LinkedHashMap<>();
            if (s instanceof Figure) e.put("fig", ((Figure) s).toJson()); else e.put("t", String.valueOf(s));
            st.add(e);
        }
        m.put("steps", st);
        if (fig != null) m.put("fig", fig.toJson());
        m.put("needFrac", needFrac); m.put("frac", frac); m.put("neg", neg); m.put("isLong", isLong);
        return m;
    }

    public static Question fromJson(Object o) {
        Map<String, Object> m = Json.obj(o);
        Question q = new Question();
        q.sid = Json.str(m.get("sid"), ""); q.topic = Json.str(m.get("topic"), ""); q.key = Json.str(m.get("key"), "");
        q.kind = Json.str(m.get("kind"), "num"); q.prompt = Json.str(m.get("prompt"), ""); q.lead = Json.str(m.get("lead"), "");
        q.sub = Json.str(m.get("sub"), ""); q.tip = Json.str(m.get("tip"), ""); q.ex = Json.str(m.get("ex"), "");
        q.show = Json.str(m.get("show"), ""); q.text = Json.str(m.get("text"), ""); q.ans = Json.num(m.get("ans"), 0);
        for (Object c : Json.arr(m.get("choices"))) q.choices.add(Json.str(c, ""));
        q.correct = Json.integer(m.get("correct"), -1);
        for (Object s : Json.arr(m.get("steps"))) {
            Map<String, Object> e = Json.obj(s);
            if (e.containsKey("fig")) q.steps.add(Figure.fromJson(e.get("fig"))); else q.steps.add(Json.str(e.get("t"), ""));
        }
        if (m.get("fig") != null) q.fig = Figure.fromJson(m.get("fig"));
        q.needFrac = Json.bool(m.get("needFrac"), false); q.frac = Json.bool(m.get("frac"), false);
        q.neg = Json.bool(m.get("neg"), false); q.isLong = Json.bool(m.get("isLong"), false);
        return q;
    }
}
