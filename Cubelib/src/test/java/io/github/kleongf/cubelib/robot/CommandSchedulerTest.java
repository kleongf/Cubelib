package io.github.kleongf.cubelib.robot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.kleongf.cubelib.fsm.State;
import io.github.kleongf.cubelib.fsm.StateMachine;
import io.github.kleongf.cubelib.fsm.Transition;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CommandSchedulerTest {
    private final CommandScheduler scheduler = new CommandScheduler();

    static class FakeSubsystem implements Subsystem {
        int inits, starts, periodics;

        @Override public void init() { inits++; }
        @Override public void start() { starts++; }
        @Override public void periodic() { periodics++; }
    }

    /** A command whose single state finishes when {@code finished} is set. */
    static class FakeCommand {
        final AtomicInteger enters = new AtomicInteger();
        final AtomicInteger exits = new AtomicInteger();
        final AtomicBoolean finished = new AtomicBoolean(false);
        final Command command;

        FakeCommand(Subsystem... requirements) {
            command = new Command(new StateMachine(
                    new State()
                            .onEnter(enters::incrementAndGet)
                            .onExit(exits::incrementAndGet)
                            .transition(new Transition(finished::get))),
                    requirements);
        }
    }

    @Test
    public void scheduleStartsCommandAndLocksRequirements() {
        FakeSubsystem sub = new FakeSubsystem();
        FakeCommand cmd = new FakeCommand(sub);

        scheduler.schedule(cmd.command);

        assertEquals(1, cmd.enters.get());
        assertTrue(scheduler.isScheduled(cmd.command));
        assertTrue(scheduler.isBusy(sub));
    }

    @Test
    public void finishingReleasesRequirements() {
        FakeSubsystem sub = new FakeSubsystem();
        FakeCommand cmd = new FakeCommand(sub);

        scheduler.schedule(cmd.command);
        cmd.finished.set(true);
        scheduler.run();

        assertEquals(1, cmd.exits.get());
        assertFalse(scheduler.isScheduled(cmd.command));
        assertFalse(scheduler.isBusy(sub));
    }

    @Test
    public void conflictingScheduleCancelsAndTakesOver() {
        FakeSubsystem sub = new FakeSubsystem();
        FakeCommand a = new FakeCommand(sub);
        FakeCommand b = new FakeCommand(sub);

        scheduler.schedule(a.command);
        scheduler.schedule(b.command);

        assertEquals(1, a.exits.get());
        assertFalse(scheduler.isScheduled(a.command));
        assertTrue(scheduler.isScheduled(b.command));
        assertTrue(scheduler.isBusy(sub));
    }

    @Test
    public void schedulingAnActiveCommandIsANoOp() {
        FakeCommand cmd = new FakeCommand(new FakeSubsystem());

        scheduler.schedule(cmd.command);
        scheduler.schedule(cmd.command);

        assertEquals(1, cmd.enters.get());
    }

    @Test
    public void independentSubsystemsDoNotConflict() {
        FakeCommand a = new FakeCommand(new FakeSubsystem());
        FakeCommand b = new FakeCommand(new FakeSubsystem());

        scheduler.schedule(a.command);
        scheduler.schedule(b.command);

        assertTrue(scheduler.isScheduled(a.command));
        assertTrue(scheduler.isScheduled(b.command));
        assertEquals(0, a.exits.get());
    }

    @Test
    public void cancelReleasesRequirements() {
        FakeSubsystem sub = new FakeSubsystem();
        FakeCommand cmd = new FakeCommand(sub);

        scheduler.schedule(cmd.command);
        scheduler.cancel(cmd.command);

        assertEquals(1, cmd.exits.get());
        assertFalse(scheduler.isBusy(sub));
    }

    @Test
    public void commandCanBeRescheduledAfterFinishing() {
        FakeCommand cmd = new FakeCommand(new FakeSubsystem());

        scheduler.schedule(cmd.command);
        cmd.finished.set(true);
        scheduler.run();
        cmd.finished.set(false);
        scheduler.schedule(cmd.command);

        assertEquals(2, cmd.enters.get());
        assertTrue(scheduler.isScheduled(cmd.command));
    }

    @Test
    public void robotCallsEachSubsystemLifecycleMethodExactlyOnce() {
        FakeSubsystem a = new FakeSubsystem();
        FakeSubsystem b = new FakeSubsystem();
        Robot robot = new Robot() {
            { register(a, b, a); }
        };

        robot.init();
        robot.start();
        robot.periodic();

        for (FakeSubsystem sub : new FakeSubsystem[] {a, b}) {
            assertEquals(1, sub.inits);
            assertEquals(1, sub.starts);
            assertEquals(1, sub.periodics);
        }
    }
}
