package com.recallrocket.app.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The weekly question feed. The index file lists packs:
 * {"version":1,"packs":[{"id":"2026-12-14","url":"packs/2026-12-14.json","count":40}]}
 * Pack URLs may be relative to the index file.
 */
public final class Feed {
    private Feed() {}

    public static final class PackRef { public String id, url; public int count; }

    public static List<PackRef> parseIndex(String json, String indexUrl) {
        List<PackRef> out = new ArrayList<>();
        Map<String, Object> m = Json.obj(Json.parse(json));
        for (Object o : Json.arr(m.get("packs"))) {
            Map<String, Object> e = Json.obj(o);
            PackRef r = new PackRef();
            r.id = Json.str(e.get("id"), "");
            String u = Json.str(e.get("url"), Json.str(e.get("file"), ""));
            if (r.id.isEmpty() || u.isEmpty()) continue;
            r.url = resolve(indexUrl, u);
            r.count = Json.integer(e.get("count"), 0);
            out.add(r);
        }
        return out;
    }

    public static String resolve(String base, String rel) {
        if (rel.startsWith("http://") || rel.startsWith("https://")) return rel;
        int q = base.indexOf('?');
        String b = q >= 0 ? base.substring(0, q) : base;
        int slash = b.lastIndexOf('/');
        return (slash >= 0 ? b.substring(0, slash + 1) : b + "/") + (rel.startsWith("/") ? rel.substring(1) : rel);
    }

    /** A GitHub repository address becomes the raw address of its feed index. */
    public static String normalizeUrl(String input) {
        String u = input.trim();
        if (u.isEmpty()) return u;
        if (!u.startsWith("http")) u = "https://" + u;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^https?://github\\.com/([^/]+)/([^/#?]+)/?$").matcher(u);
        if (m.find()) return "https://raw.githubusercontent.com/" + m.group(1) + "/" + m.group(2).replaceAll("\\.git$", "") + "/main/feed/index.json";
        return u;
    }
}
