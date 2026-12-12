package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A set of fact cards. Line format: A | B | extras
 * extras: "~example", "#group" (cards in a group are never each other's wrong choices), or "wrong 1; wrong 2; wrong 3".
 * Term decks: A = term, B = definition. QA decks (qa = true) or lines with wrong answers: A = question, B = answer.
 */
public final class Deck {
    public static final class Card {
        public int i;
        public String a = "", b = "", ex = "", g = "";
        public List<String> wrong;
        public boolean qa;
    }

    public String id = "", name = "", desc = "", ask = "t", pt = "{d}", ptl = "", pd = "What does “{t}” mean?", pdl = "", qal = "";
    public double rev;
    public boolean qa, typed;
    /** builtin, feed, or mine */
    public String source = "builtin";
    public String subject = "";
    public final List<Card> cards = new ArrayList<>();

    public static Deck fromJson(Map<String, Object> m, String subject, String source) {
        Deck d = new Deck();
        d.subject = subject;
        d.source = source;
        d.id = Json.str(m.get("id"), "deck");
        d.name = Json.str(m.get("name"), d.id);
        d.ask = Json.str(m.get("ask"), "t");
        d.rev = Json.num(m.get("rev"), 0);
        d.pt = Json.str(m.get("pt"), "{d}");
        d.ptl = Json.str(m.get("ptl"), "");
        d.pd = Json.str(m.get("pd"), "What does “{t}” mean?");
        d.pdl = Json.str(m.get("pdl"), "");
        d.qa = Json.bool(m.get("qa"), false);
        d.qal = Json.str(m.get("qal"), "");
        d.parseLines(Json.str(m.get("items"), ""));
        d.desc = Json.str(m.get("desc"), d.cards.size() + " cards");
        return d;
    }

    public void parseLines(String items) {
        cards.clear();
        int i = 0;
        for (String raw : items.split("\n")) {
            String ln = raw.trim();
            if (ln.isEmpty()) continue;
            String[] parts = ln.split("\\s+\\|\\s+");
            Card c = new Card();
            c.i = i++;
            c.a = parts[0].trim();
            c.b = parts.length > 1 ? parts[1].trim() : "";
            for (int k = 2; k < parts.length; k++) {
                String p = parts[k].trim();
                if (p.startsWith("~")) c.ex = p.substring(1).trim();
                else if (p.startsWith("#")) c.g = p.substring(1);
                else {
                    c.wrong = new ArrayList<>();
                    for (String w : p.split("\\s*;\\s*")) if (!w.isEmpty()) c.wrong.add(w);
                }
            }
            c.qa = qa || c.wrong != null;
            cards.add(c);
        }
    }

    /** Builds a custom deck from pasted lines like "word - meaning". */
    public static Deck user(String id, String name, String text, boolean typed) {
        Deck d = new Deck();
        d.id = id; d.name = name; d.typed = typed; d.source = "mine"; d.subject = "mine";
        d.ask = "t"; d.rev = typed ? 0 : .3; d.pt = "{d}"; d.ptl = "Which word matches?"; d.pd = "What does “{t}” mean?";
        int i = 0;
        for (String raw : text.split("\n")) {
            String[] p = splitLine(raw.trim());
            if (p == null) continue;
            Card c = new Card();
            c.i = i++; c.a = p[0]; c.b = p[1];
            d.cards.add(c);
        }
        d.desc = d.cards.size() + " cards" + (typed ? " · type the answers" : "");
        return d;
    }

    public static String[] splitLine(String ln) {
        if (ln.isEmpty()) return null;
        String[] seps = {"\t", " | ", "|", " - ", " – ", " — ", " = ", "=", ": ", ":", ","};
        for (String s : seps) {
            int k = ln.indexOf(s);
            if (k > 0) {
                String a = ln.substring(0, k).trim(), b = ln.substring(k + s.length()).trim();
                if (!a.isEmpty() && !b.isEmpty()) return new String[]{a, b};
            }
        }
        return null;
    }

    public static int countLines(String text) {
        int n = 0;
        for (String raw : text.split("\n")) if (splitLine(raw.trim()) != null) n++;
        return n;
    }

    public Map<String, Object> toJsonMeta() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("name", name);
        return m;
    }
}
