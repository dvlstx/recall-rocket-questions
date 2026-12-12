package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A small drawing that goes with a question or an explanation step. */
public final class Figure {
    /** rect, tri, para, trap, box, grid, numline */
    public String type;
    /** Labels for shapes, already formatted with units. */
    public List<String> labels = new ArrayList<>();
    /** Points: pairs (x, y) for grid, single values for numline. */
    public List<Integer> pts = new ArrayList<>();
    public boolean segment;
    public int lo, hi;

    public static Figure shape(String type, String... labels) {
        Figure f = new Figure();
        f.type = type;
        for (String l : labels) f.labels.add(l);
        return f;
    }
    public static Figure grid(boolean segment, int... xy) {
        Figure f = new Figure();
        f.type = "grid";
        f.segment = segment;
        for (int v : xy) f.pts.add(v);
        return f;
    }
    public static Figure numline(int lo, int hi, int... values) {
        Figure f = new Figure();
        f.type = "numline";
        f.lo = lo; f.hi = hi;
        for (int v : values) f.pts.add(v);
        return f;
    }
    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("labels", new ArrayList<Object>(labels));
        List<Object> p = new ArrayList<>(); for (int v : pts) p.add((double) v);
        m.put("pts", p);
        m.put("segment", segment);
        m.put("lo", (double) lo);
        m.put("hi", (double) hi);
        return m;
    }
    public static Figure fromJson(Object o) {
        Map<String, Object> m = Json.obj(o);
        Figure f = new Figure();
        f.type = Json.str(m.get("type"), "rect");
        for (Object l : Json.arr(m.get("labels"))) f.labels.add(Json.str(l, ""));
        for (Object p : Json.arr(m.get("pts"))) f.pts.add(Json.integer(p, 0));
        f.segment = Json.bool(m.get("segment"), false);
        f.lo = Json.integer(m.get("lo"), 0);
        f.hi = Json.integer(m.get("hi"), 0);
        return f;
    }
}
