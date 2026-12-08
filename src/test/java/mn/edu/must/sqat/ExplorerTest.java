package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExplorerTest {

    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final int[] INITIAL = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    private int total = 0;
    private int violations = 0;
    private String shortest = null;

    @Test
    void invariantsHoldUpToDepth5() {
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int start : INITIAL) {
                explore(start, depth, new ArrayList<>());
            }
        }
        System.out.println("Нийт шалгасан дараалал (хоосонтой): " + total);
        System.out.println("Хоосон дарааллыг тооцохгүй: " + (total - INITIAL.length));
        System.out.println("Зөрчилтэй дарааллын тоо: " + violations);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "олдсонгүй" : shortest));
        assertEquals(0, violations, "Инвариант зөрчигдсөн: " + shortest);
    }

    private void explore(int start, int depth, List<String> sequence) {
        if (sequence.size() == depth) {
            run(start, sequence);
            return;
        }
        for (String event : EVENTS) {
            sequence.add(event);
            explore(start, depth, sequence);
            sequence.remove(sequence.size() - 1);
        }
    }

    private void run(int start, List<String> sequence) {
        GumballMachine m = new GumballMachine(start);
        for (String event : sequence) {
            apply(m, event);
        }
        total++;
        String broken = brokenInvariants(m);
        if (!broken.isEmpty()) {
            violations++;
            if (shortest == null) {
                shortest = "эхний бохь=" + start + ", дараалал=" + sequence + ", зөрчсөн:" + broken;
            }
        }
    }

    private void apply(GumballMachine m, String event) {
        switch (event) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin" -> m.ejectCoin();
            case "turnCrank" -> m.turnCrank();
            case "refill(2)" -> m.refill(2);
            default -> throw new IllegalArgumentException(event);
        }
    }

    private String brokenInvariants(GumballMachine m) {
        String broken = "";
        if (m.getGumballs() < 0) broken += " I1";
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) broken += " I2";
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) broken += " I3";
        return broken;
    }
}
