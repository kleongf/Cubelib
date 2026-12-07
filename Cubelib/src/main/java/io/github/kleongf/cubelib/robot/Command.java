package io.github.kleongf.cubelib.robot;

import io.github.kleongf.cubelib.fsm.StateMachine;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A {@link StateMachine} that owns some subsystems while it runs. Scheduling a command cancels any
 * running command that needs one of the same subsystems. A command can be scheduled again after it
 * finishes or is cancelled.
 */
public class Command {
    private final StateMachine stateMachine;
    private final List<Subsystem> requirements;

    public Command(StateMachine stateMachine, Subsystem... requirements) {
        this.stateMachine = stateMachine;
        this.requirements = Collections.unmodifiableList(Arrays.asList(requirements.clone()));
    }

    public List<Subsystem> getRequirements() {
        return requirements;
    }

    public boolean isFinished() {
        return stateMachine.isFinished();
    }

    void start() {
        stateMachine.start();
    }

    void periodic() {
        stateMachine.periodic();
    }

    void interrupt() {
        stateMachine.interrupt();
    }
}
