package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Мини bounded model checker: гүн 0..5, iterative deepening (BFS дарааллаар). */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, String e) {
        switch (e) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin" -> m.ejectCoin();
            case "turnCrank" -> m.turnCrank();
            case "refill(2)" -> m.refill(2);
            default -> throw new IllegalArgumentException(e);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, эсвэл null. */
    static String check(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3";
        return null;
    }

    /** Өгөгдсөн урттай бүх дарааллууд (4^depth). */
    static List<List<String>> sequences(int depth) {
        List<List<String>> cur = new ArrayList<>();
        cur.add(new ArrayList<>());
        for (int d = 0; d < depth; d++) {
            List<List<String>> next = new ArrayList<>();
            for (List<String> s : cur)
                for (String e : EVENTS) {
                    List<String> t = new ArrayList<>(s);
                    t.add(e);
                    next.add(t);
                }
            cur = next;
        }
        return cur;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        int total = 0, nonEmpty = 0, violations = 0;
        String firstInfo = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int initial : INITIALS) {
                for (List<String> seq : sequences(depth)) {
                    GumballMachine m = new GumballMachine(initial);
                    for (String e : seq) apply(m, e);
                    total++;
                    if (depth > 0) nonEmpty++;
                    String bad = check(m);
                    if (bad != null) {
                        violations++;
                        if (firstInfo == null)
                            firstInfo = "initial=" + initial + " sequence=" + seq
                                    + " (depth " + depth + ") violated=" + bad
                                    + " state=" + m.getState() + " hasCoin=" + m.hasCoin()
                                    + " gumballs=" + m.getGumballs();
                    }
                }
            }
        }

        System.out.println("=== CHECKER RESULT ===");
        System.out.println("Total executions checked (incl. empty): " + total);
        System.out.println("Total executions checked (non-empty):   " + nonEmpty);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (firstInfo == null ? "none (no violation up to depth " + MAX_DEPTH + ")" : firstInfo));

        assertEquals(4095, total, "bounded search must cover every sequence");
        assertEquals(0, violations, "invariant violated; shortest counterexample: " + firstInfo);
    }
}
