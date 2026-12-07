package io.github.kleongf.cubelib.fsm;

import java.util.function.BooleanSupplier;

/**
 * Leaves the owning {@link State} once its condition is true. With no next state, the machine
 * advances to the following state in order.
 */
public class Transition {
    private final BooleanSupplier condition;
    private final String nextState;
    private boolean active;

    public Transition(BooleanSupplier condition, String nextState) {
        if (condition == null) throw new IllegalArgumentException("Transition condition cannot be null");
        this.condition = condition;
        this.nextState = nextState;
    }

    public Transition(BooleanSupplier condition) {
        this(condition, null);
    }

    void start() {
        active = true;
    }

    /** Latches once the condition is seen true, so a brief pulse still counts after minTime. */
    void run() {
        if (active && condition.getAsBoolean()) {
            active = false;
        }
    }

    boolean isFinished() {
        return !active;
    }

    public String getNextState() {
        return nextState;
    }
}
