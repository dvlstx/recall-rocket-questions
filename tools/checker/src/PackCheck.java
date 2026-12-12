import com.recallrocket.app.core.*;
import java.nio.file.*;
import java.util.*;

/**
 * Loads the app's built-in questions plus every pack in feed/index.json exactly the way the app does,
 * then checks the feed's toss-ups with the app's own answer checker:
 *  - each toss-up accepts its main answer and every "accept" entry
 *  - no toss-up's answer is accepted for a different toss-up in the same category
 *  - feed decks load and make valid 4-choice questions
 * Usage: java -cp out PackCheck tools/checker/content.json feed/index.json
 */
public class PackCheck {
    static int fails = 0;
    static void fail(String m) { fails++; System.out.println("FAIL " + m); }

    public static void main(String[] a) throws Exception {
        Path content = Paths.get(a[0]), index = Paths.get(a[1]);
        Content c = new Content();
        c.loadBuiltIn(read(content));
        List<Feed.PackRef> refs = Feed.parseIndex(read(index), index.toUri().toString());
        for (Feed.PackRef r : refs) {
            Path p = Paths.get(java.net.URI.create(r.url));
            int[] got = c.applyPack(read(p));
            System.out.println(r.id + ": " + got[0] + " toss-ups, " + got[1] + " flashcards loaded");
            if (got[0] + got[1] == 0) fail(r.id + " loaded nothing (bad format, or a duplicate pack id?)");
        }
        int checked = 0;
        for (List<QrItem> l : c.qr.values()) for (QrItem q : l) {
            if (!q.id.startsWith("f:")) continue;
            checked++;
            for (String s : q.acc) if (!Checker.qr(q, s)) fail(q.id + " (" + q.ans + ") rejects its own accepted answer '" + s + "'");
            for (QrItem o : l) {
                if (o == q) continue;
                if (Checker.qr(o, q.ans)) fail("answer '" + q.ans + "' (" + q.id + ") would be marked right for " + o.id + " (" + o.ans + ")");
                if (!o.id.startsWith("f:") && Checker.qr(q, o.ans)) fail("built-in answer '" + o.ans + "' would be marked right for " + q.id + " (" + q.ans + ")");
            }
        }
        Progress prog = new Progress();
        for (Map.Entry<String, List<Deck>> e : c.decks.entrySet()) for (Deck d : e.getValue()) {
            if (!d.source.equals("feed")) continue;
            for (int i = 0; i < 300; i++) {
                Question q = c.deckQ(e.getKey(), d, c.pickCard(e.getKey(), d, prog));
                if (q.kind.equals("mc") && (q.correct < 0 || q.choices.size() < 4 || new HashSet<>(q.choices).size() != q.choices.size())) {
                    fail("deck " + d.id + " made a bad question: " + q.prompt + " " + q.choices); break;
                }
            }
        }
        System.out.println(checked + " feed toss-ups checked. " + (fails == 0 ? "ALL CHECKS PASSED" : fails + " PROBLEM(S)"));
        System.exit(fails == 0 ? 0 : 1);
    }

    static String read(Path p) throws Exception { return new String(Files.readAllBytes(p), "UTF-8"); }
}
