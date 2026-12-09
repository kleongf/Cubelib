package io.github.kleongf.cubelib.fsm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.kleongf.cubelib.time.FakeClock;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class StateMachineTest {
    private final FakeClock clock = new FakeClock();

    @Test
    public void transitionAdvancesAndFallsOffEnd() {
        AtomicInteger enters = new AtomicInteger();
        AtomicInteger exits = new AtomicInteger();
        AtomicBoolean done = new AtomicBoolean(false);

        StateMachine sm = new StateMachine(clock,
                new State()
                        .onEnter(enters::incrementAndGet)
                        .onExit(exits::incrementAndGet)
                        .transition(new Transition(done::get)));

        sm.start();
        assertEquals(1, enters.get());
        sm.periodic();
        assertFalse(sm.isFinished());

        done.set(true);
        sm.periodic();
        assertTrue(sm.isFinished());
        assertEquals(1, exits.get());
    }

    @Test
    public void sequentialStatesAdvanceByIndexWhenNoNamedTransition() {
        AtomicBoolean advance = new AtomicBoolean(false);
        AtomicInteger secondEnters = new AtomicInteger();

        StateMachine sm = new StateMachine(clock,
                new State().transition(new Transition(advance::get)),
                new State().onEnter(secondEnters::incrementAndGet));

        sm.start();
        advance.set(true);
        sm.periodic();

        assertEquals(1, secondEnters.get());
        assertFalse(sm.isFinished());
    }

    @Test
    public void namedTransitionCanBranchNonSequentially() {
        AtomicInteger parkEnters = new AtomicInteger();

        StateMachine sm = new StateMachine(clock,
                new State("start").transition(new Transition(() -> true, "park")),
                new State("middle"),
                new State("park").onEnter(parkEnters::incrementAndGet));

        sm.start();
        sm.periodic();

        assertEquals(1, parkEnters.get());
    }

    @Test
    public void minTimeDelaysFinishEvenIfConditionIsAlreadyTrue() {
        StateMachine sm = new StateMachine(clock,
                new State().minTime(100).transition(new Transition(() -> true)));

        sm.start();
        clock.advanceMillis(99);
        sm.periodic();
        assertFalse(sm.isFinished());

        clock.advanceMillis(1);
        sm.periodic();
        assertTrue(sm.isFinished());
    }

    @Test
    public void transitionPulseBeforeMinTimeStillCounts() {
        AtomicBoolean pulse = new AtomicBoolean(true);
        StateMachine sm = new StateMachine(clock,
                new State().minTime(100).transition(new Transition(pulse::get)));

        sm.start();
        sm.periodic();
        pulse.set(false);
        clock.advanceMillis(100);
        sm.periodic();

        assertTrue(sm.isFinished());
    }

    @Test
    public void maxTimeFinishesTheState() {
        StateMachine sm = new StateMachine(clock, new State().maxTime(50));

        sm.start();
        clock.advanceMillis(49);
        sm.periodic();
        assertFalse(sm.isFinished());

        clock.advanceMillis(1);
        sm.periodic();
        assertTrue(sm.isFinished());
    }

    @Test
    public void fallbackSurvivesAnEarlierRunWhereATransitionFired() {
        AtomicBoolean go = new AtomicBoolean(true);
        AtomicReference<String> entered = new AtomicReference<>("");
        StateMachine sm = new StateMachine(clock,
                new State("A").fallbackState("B").maxTime(20).transition(new Transition(go::get, "C")),
                new State("B").onEnter(() -> entered.set("B")),
                new State("C").onEnter(() -> entered.set("C")));

        sm.start();
        sm.periodic();
        assertEquals("C", entered.get());

        go.set(false);
        sm.start();
        clock.advanceMillis(20);
        sm.periodic();
        assertEquals("timing out must use the fallback, not the last run's transition", "B", entered.get());
    }

    @Test
    public void interruptRunsOnExitOnceAndStopsTheMachine() {
        AtomicInteger exits = new AtomicInteger();
        StateMachine sm = new StateMachine(clock, new State().onExit(exits::incrementAndGet));

        sm.start();
        sm.interrupt();
        sm.interrupt();

        assertTrue(sm.isFinished());
        assertEquals(1, exits.get());
    }

    @Test
    public void machineCanBeRestartedAfterFinishing() {
        AtomicInteger enters = new AtomicInteger();
        StateMachine sm = new StateMachine(clock,
                new State().onEnter(enters::incrementAndGet).transition(new Transition(() -> true)));

        sm.start();
        sm.periodic();
        sm.start();

        assertEquals(2, enters.get());
        assertFalse(sm.isFinished());
    }

    @Test
    public void currentStateNameIsNullBeforeStart() {
        StateMachine sm = new StateMachine(clock, new State("a"));

        assertNull(sm.getCurrentStateName());
    }

    @Test
    public void currentStateNameTracksNamedTransitions() {
        StateMachine sm = new StateMachine(clock,
                new State("start").transition(new Transition(() -> true, "park")),
                new State("middle"),
                new State("park"));

        sm.start();
        assertEquals("start", sm.getCurrentStateName());

        sm.periodic();
        assertEquals("park", sm.getCurrentStateName());
    }

    @Test
    public void currentStateNameFollowsSequentialAdvanceAndFallback() {
        StateMachine sm = new StateMachine(clock,
                new State("first").transition(new Transition(() -> true)),
                new State("second").maxTime(10).fallbackState("last"),
                new State("skipped"),
                new State("last"));

        sm.start();
        sm.periodic();
        assertEquals("second", sm.getCurrentStateName());

        clock.advanceMillis(10);
        sm.periodic();
        assertEquals("last", sm.getCurrentStateName());
    }

    @Test
    public void currentStateNameIsNullForUnnamedState() {
        StateMachine sm = new StateMachine(clock, new State());

        sm.start();

        assertNull(sm.getCurrentStateName());
    }

    @Test
    public void currentStateNameIsNullAfterFinishOrInterrupt() {
        StateMachine finishing = new StateMachine(clock,
                new State("only").transition(new Transition(() -> true)));
        finishing.start();
        finishing.periodic();
        assertTrue(finishing.isFinished());
        assertNull(finishing.getCurrentStateName());

        StateMachine interrupted = new StateMachine(clock, new State("only"));
        interrupted.start();
        interrupted.interrupt();
        assertNull(interrupted.getCurrentStateName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownTransitionTargetIsRejected() {
        new StateMachine(new State("a").transition(new Transition(() -> true, "typo")));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownFallbackIsRejected() {
        new StateMachine(new State("a").fallbackState("typo"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateStateNamesAreRejected() {
        new StateMachine(new State("a"), new State("a"));
    }
}
