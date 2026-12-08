package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RegressionTest {

    // Checker-ийн олсон сөрөг жишээ: эхний бохь=1, [insertCoin, turnCrank].
    // Сүүлчийн бохь гарч SOLD_OUT болсны дараа hasCoin цэвэрлэгдэх ёстой (I3).
    @Test
    void lastGumball_clearsCoinFlag_i3() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin(), "SOLD_OUT төлөвт hasCoin=false байх ёстой");
    }
}
