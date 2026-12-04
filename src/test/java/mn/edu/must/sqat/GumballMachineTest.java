
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // 1. Constructor: бохь байгаа үед IDLE
    @Test
    void testInitialStateIdle() {
        GumballMachine machine = new GumballMachine(5);

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getDispensed());
    }

    // 2. Constructor: бохь байхгүй үед SOLD_OUT
    @Test
    void testInitialStateSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertFalse(machine.hasCoin());
    }

    // 3. IDLE -> READY
    @Test
    void testInsertCoinFromIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    // 4. IDLE дээр ejectCoin үл тоомсорлогдоно
    @Test
    void testEjectCoinFromIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 5. IDLE дээр turnCrank үл тоомсорлогдоно
    @Test
    void testTurnCrankFromIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.turnCrank());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
    }

    // 6. READY дээр insertCoin үл тоомсорлогдоно
    @Test
    void testInsertCoinFromReady() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    // 7. READY -> IDLE
    @Test
    void testEjectCoinFromReady() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 8. READY -> IDLE: бохь 1-ээс их үлдсэн
    @Test
    void testTurnCrankWithMoreThanOneGumball() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }

    // 9. READY -> SOLD_OUT: сүүлийн бохь
    // Одоогоор зориудын алдааг илрүүлэхэд зориулагдсан.
    @Test
    void testTurnCrankWithLastGumball() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }

    // 10. SOLD_OUT дээр insertCoin үл тоомсорлогдоно
    @Test
    void testInsertCoinFromSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 11. SOLD_OUT дээр ejectCoin үл тоомсорлогдоно
    @Test
    void testEjectCoinFromSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
    }

    // 12. SOLD_OUT дээр turnCrank үл тоомсорлогдоно
    @Test
    void testTurnCrankFromSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
    }

    // 13. SOLD_OUT -> IDLE: refill
    @Test
    void testRefillFromSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(5));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
    }

    // 14. IDLE төлөвт refill
    @Test
    void testRefillFromIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.refill(2));
        assertEquals(5, machine.getGumballs());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
    }

    // 15. READY төлөвт refill
    @Test
    void testRefillFromReady() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.refill(2));
        assertEquals(5, machine.getGumballs());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    // 16. refill(0) хүчингүй
    @Test
    void testRefillWithZero() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.refill(0));
        assertEquals(3, machine.getGumballs());
    }

    // 17. refill(-1) хүчингүй
    @Test
    void testRefillWithNegativeValue() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.refill(-1));
        assertEquals(3, machine.getGumballs());
    }

    // 18. Сөрөг эхний утга зөвшөөрөгдөхгүй
    @Test
    void testNegativeInitialGumballs() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new GumballMachine(-1)
        );
    }

    // 19. I1: бохины тоо сөрөг байж болохгүй
    @Test
    void testInvariantI1() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();
        machine.turnCrank();

        assertTrue(machine.getGumballs() >= 0);
    }

    // 20. I2: SOLD_OUT төлөв ба бохины тоо
    @Test
    void testInvariantI2() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();
        machine.turnCrank();

        assertEquals(
            machine.getState() == GumballMachine.State.SOLD_OUT,
            machine.getGumballs() == 0
        );
    }

    // 21. I3: зоостой эсэх ба READY төлөв
    @Test
    void testInvariantI3() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();
        machine.turnCrank();

        assertEquals(
            machine.hasCoin(),
            machine.getState() == GumballMachine.State.READY
        );
    }
    @Test
    void testRegressionLastGumballMustClearCoin() {
        GumballMachine machine = new GumballMachine(1);

        assertEquals(GumballMachine.State.IDLE, machine.getState());

        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }
}
