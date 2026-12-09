package io.github.kleongf.cubelib.fsm;

import io.github.kleongf.cubelib.time.Clock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs {@link State}s in order, or jumps by name when a transition or fallback names a state.
 * Call {@link #periodic()} once per loop. A machine can be started again after it finishes.
 */
public class StateMachine {
    private final List<State> states;
    private final Map<String, Integer> indexByName = new HashMap<>();
    private int index;
    private boolean running;

    public StateMachine(State... states) {
        this(Clock.SYSTEM, states);
    }

    /**
     * @throws IllegalArgumentException if two states share a name, or a transition or fallback
     *                                  names a state that is not in this machine
     */
    public StateMachine(Clock clock, State... states) {
        this.states = Arrays.asList(states.clone());
        for (int i = 0; i < states.length; i++) {
            State state = states[i];
            state.setClock(clock);
            String name = state.getName();
            if (name != null && indexByName.put(name, i) != null) {
                throw new IllegalArgumentException("Duplicate state name: " + name);
            }
        }
        for (State state : states) {
            for (String target : state.referencedStates()) {
                if (!indexByName.containsKey(target)) {
                    throw new IllegalArgumentException("Unknown state name: " + target);
                }
            }
        }
    }

    public void start() {
        if (states.isEmpty()) return;
        index = 0;
        running = true;
        states.get(0).start();
    }

    public void periodic() {
        if (!running) return;

        State current = states.get(index);
        current.run();
        if (!current.isFinished()) return;

        String nextName = current.getNextState();
        int nextIndex = nextName != null ? indexByName.get(nextName) : index + 1;
        if (nextIndex < states.size()) {
            index = nextIndex;
            states.get(index).start();
        } else {
            running = false;
        }
    }

    /** Stops the machine, running the current state's exit action. Does nothing if not running. */
    public void interrupt() {
        if (!running) return;
        running = false;
        states.get(index).interrupt();
    }

    public boolean isFinished() {
        return !running;
    }

    /** Name of the state the machine is in, or null if it is not running or that state has no name. */
    public String getCurrentStateName() {
        return running ? states.get(index).getName() : null;
    }
}
