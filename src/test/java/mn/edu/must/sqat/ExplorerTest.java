package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExplorerTest {

    private static final int MAX_DEPTH = 5;

    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};

    private static final String[] EVENTS = {
            "insertCoin",
            "ejectCoin",
            "turnCrank",
            "refill(2)"
    };

    private int totalExecutions = 0;
    private int violationCount = 0;

    private String shortestCounterexample = null;

    @Test
    void exploreAllSequencesAndCheckInvariants() {

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {

            for (int initial : INITIAL_GUMBALLS) {

                List<String> sequence = new ArrayList<>();

                explore(initial, depth, sequence);
            }
        }

        System.out.println("========== MODEL CHECKER RESULTS ==========");
        System.out.println("Maximum depth: " + MAX_DEPTH);
        System.out.println("Total executions: " + totalExecutions);
        System.out.println("Violation count: " + violationCount);

        if (shortestCounterexample != null) {
            System.out.println("Shortest counterexample:");
            System.out.println(shortestCounterexample);
        } else {
            System.out.println("No counterexample found.");
        }

        System.out.println("============================================");

        assertEquals(0, violationCount,
                "Model checker found invariant violations!");
    }

    private void explore(int initial, int remainingDepth,
                         List<String> sequence) {

        if (remainingDepth == 0) {
            checkSequence(initial, sequence);
            return;
        }

        for (String event : EVENTS) {

            sequence.add(event);

            explore(initial, remainingDepth - 1, sequence);

            sequence.remove(sequence.size() - 1);
        }
    }

    private void checkSequence(int initial, List<String> sequence) {

        GumballMachine machine = new GumballMachine(initial);

        for (String event : sequence) {
            applyEvent(machine, event);
        }

        totalExecutions++;

        List<String> violations = checkInvariants(machine);

        if (!violations.isEmpty()) {

            violationCount++;

            if (shortestCounterexample == null) {

                shortestCounterexample =
                        "Initial gumballs: " + initial
                        + ", Sequence: " + sequence
                        + ", Violations: " + violations;
            }

            System.out.println(
                    "VIOLATION: Initial=" + initial
                    + ", Sequence=" + sequence
                    + ", Violations=" + violations
            );
        }
    }

    private void applyEvent(GumballMachine machine, String event) {

        switch (event) {

            case "insertCoin":
                machine.insertCoin();
                break;

            case "ejectCoin":
                machine.ejectCoin();
                break;

            case "turnCrank":
                machine.turnCrank();
                break;

            case "refill(2)":
                machine.refill(2);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown event: " + event);
        }
    }

    private List<String> checkInvariants(GumballMachine machine) {

        List<String> violations = new ArrayList<>();

        // I1: gumballs >= 0
        if (machine.getGumballs() < 0) {
            violations.add("I1 violated: gumballs < 0");
        }

        // I2: SOLD_OUT iff gumballs == 0
        boolean soldOut =
                machine.getState() == GumballMachine.State.SOLD_OUT;

        boolean noGumballs = machine.getGumballs() == 0;

        if (soldOut != noGumballs) {
            violations.add("I2 violated");
        }

        // I3: hasCoin iff state == READY
        boolean ready =
                machine.getState() == GumballMachine.State.READY;

        if (machine.hasCoin() != ready) {
            violations.add("I3 violated");
        }

        return violations;
    }
}