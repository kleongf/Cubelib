package io.github.kleongf.cubelib.fsm;

import io.github.kleongf.cubelib.time.Clock;

import java.util.ArrayList;
import java.util.List;

/**
 * One step of a {@link StateMachine}. A state finishes when a transition fires (after
 * {@link #minTime}) or when {@link #maxTime} runs out, in which case the machine goes to the
 * {@link #fallbackState} if one is set, otherwise to the next state in order.
 *
 * <p>Times are in milliseconds.
 */
public class State {
    private final String name;
    private final List<Transition> transitions = new ArrayList<>();
    private Runnable entryRunnable;
    private Runnable exitRunnable;
    private double minTime = 0;
    private double maxTime = Double.POSITIVE_INFINITY;
    private String fallbackState;

    private Clock clock = Clock.SYSTEM;
    private long startNanos;
    private boolean running;
    private String nextState;

    public State() {
        this(null);
    }

    public State(String name) {
        this.name = name;
    }

    public State transition(Transition transition) {
        transitions.add(transition);
        return this;
    }

    public State onEnter(Runnable runnable) {
        this.entryRunnable = runnable;
        return this;
    }

    public State onExit(Runnable runnable) {
        this.exitRunnable = runnable;
        return this;
    }

    public State minTime(double milliseconds) {
        this.minTime = milliseconds;
        return this;
    }

    public State maxTime(double milliseconds) {
        this.maxTime = milliseconds;
        return this;
    }

    public State fallbackState(String fallbackState) {
        if (fallbackState == null) throw new IllegalArgumentException("Fallback state cannot be null");
        this.fallbackState = fallbackState;
        return this;
    }

    void setClock(Clock clock) {
        this.clock = clock;
    }

    void start() {
        startNanos = clock.nanoTime();
        running = true;
        nextState = fallbackState;
        for (Transition transition : transitions) {
            transition.start();
        }
        if (entryRunnable != null) {
            entryRunnable.run();
        }
    }

    void run() {
        if (!running) return;

        double elapsed = elapsedMilliseconds();
        for (Transition transition : transitions) {
            transition.run();
            if (transition.isFinished() && elapsed >= minTime) {
                nextState = transition.getNextState();
                finish();
                return;
            }
        }
        if (elapsed >= maxTime) {
            finish();
        }
    }

    void interrupt() {
        if (running) finish();
    }

    private void finish() {
        running = false;
        if (exitRunnable != null) exitRunnable.run();
    }

    private double elapsedMilliseconds() {
        return (clock.nanoTime() - startNanos) / 1e6;
    }

    /** Names this state can jump to, for validation when the machine is built. */
    List<String> referencedStates() {
        List<String> names = new ArrayList<>();
        if (fallbackState != null) names.add(fallbackState);
        for (Transition transition : transitions) {
            if (transition.getNextState() != null) names.add(transition.getNextState());
        }
        return names;
    }

    /** Where the machine goes next, or null to advance to the following state in order. */
    String getNextState() {
        return nextState;
    }

    public String getName() {
        return name;
    }

    public boolean isFinished() {
        return !running;
    }
}
