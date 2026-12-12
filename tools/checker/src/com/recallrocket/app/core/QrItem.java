package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A Quick Recall toss-up: written ahead of time, from the weekly feed, or a math word problem made fresh. */
public final class QrItem {
    public String id = "", cat = "", text = "", ans = "", why = "";
    public boolean strict, gen;
    public double num;
    public List<String> acc = new ArrayList<>();
    public List<String> steps = new ArrayList<>();

    public static QrItem fromJson(Object o) {
        Map<String, Object> m = Json.obj(o);
        QrItem q = new QrItem();
        q.id = Json.str(m.get("id"), "");
        q.cat = Json.str(m.get("cat"), "sci");
        q.text = Json.str(m.get("text"), "");
        String a = Json.str(m.get("ans"), "");
        q.strict = Json.bool(m.get("strict"), a.startsWith("="));
        q.ans = a.startsWith("=") ? a.substring(1) : a;
        q.why = Json.str(m.get("why"), "");
        q.gen = Json.bool(m.get("gen"), false);
        q.num = Json.num(m.get("num"), 0);
        Object acc = m.containsKey("acc") ? m.get("acc") : m.get("accept");
        for (Object x : Json.arr(acc)) q.acc.add(Json.str(x, ""));
        if (!q.acc.contains(q.ans)) q.acc.add(0, q.ans);
        for (Object x : Json.arr(m.get("steps"))) q.steps.add(Json.str(x, ""));
        return q;
    }

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("cat", cat); m.put("text", text); m.put("ans", ans); m.put("why", why);
        m.put("strict", strict); m.put("gen", gen); m.put("num", num);
        m.put("acc", new ArrayList<Object>(acc));
        m.put("steps", new ArrayList<Object>(steps));
        return m;
    }

    /** Accepted answers other than the main one, for showing after a miss. */
    public List<String> alternates() {
        List<String> out = new ArrayList<>();
        for (String a : acc) if (!a.equals(ans) && !out.contains(a)) out.add(a);
        return out;
    }

    public String[] words() { return text.trim().split("\\s+"); }
}
