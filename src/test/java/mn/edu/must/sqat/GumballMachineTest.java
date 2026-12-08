package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GumballMachineTest {

    private GumballMachine ready(int n) {
        GumballMachine m = new GumballMachine(n);
        m.insertCoin();
        return m;
    }

    private void check(GumballMachine m, GumballMachine.State state,
                       boolean hasCoin, int gumballs, int dispensed) {
        assertEquals(state, m.getState(), "state");
        assertEquals(hasCoin, m.hasCoin(), "hasCoin");
        assertEquals(gumballs, m.getGumballs(), "gumballs");
        assertEquals(dispensed, m.getDispensed(), "dispensed");
    }

    @Test
    void init_withGumballs_isIdle() {
        check(new GumballMachine(3), IDLE, false, 3, 0);
    }

    @Test
    void init_withZero_isSoldOut() {
        check(new GumballMachine(0), SOLD_OUT, false, 0, 0);
    }

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        check(m, READY, true, 3, 0);
    }

    @Test
    void idle_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        check(m, IDLE, false, 3, 0);
    }

    @Test
    void idle_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        check(m, IDLE, false, 3, 0);
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        check(m, IDLE, false, 5, 0);
    }

    @Test
    void ready_insertCoin_isRejected() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        check(m, READY, true, 3, 0);
    }

    @Test
    void ready_ejectCoin_goesIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        check(m, IDLE, false, 3, 0);
    }

    @Test
    void ready_turnCrankWithMany_goesIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        check(m, IDLE, false, 2, 1);
    }

    @Test
    void ready_turnCrankWithLast_goesSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        check(m, SOLD_OUT, false, 0, 1);
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        check(m, READY, true, 5, 0);
    }

    @Test
    void soldOut_insertCoin_isRejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        check(m, SOLD_OUT, false, 0, 0);
    }

    @Test
    void soldOut_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        check(m, SOLD_OUT, false, 0, 0);
    }

    @Test
    void soldOut_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        check(m, SOLD_OUT, false, 0, 0);
    }

    @Test
    void soldOut_refill_goesIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        check(m, IDLE, false, 2, 0);
    }
}
