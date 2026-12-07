package io.github.kleongf.cubelib.controllers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.kleongf.cubelib.time.FakeClock;

import org.junit.Test;

public class PIDControllerTest {
    private static final double EPS = 1e-9;
    private final FakeClock clock = new FakeClock();

    @Test
    public void proportionalOnly() {
        PIDController pid = new PIDController(2, 0, 0, clock);
        assertEquals(20, pid.calculate(0, 10), EPS);
    }

    @Test
    public void gammaOneGivesDerivativeKickOnSetpointStep() {
        PIDController pid = new PIDController(0, 0, 1, clock);
        pid.calculate(0, 0);
        clock.advanceMillis(100);
        assertEquals(10 / 0.1, pid.calculate(0, 10), 1e-6);
    }

    @Test
    public void gammaZeroRemovesDerivativeKick() {
        PIDController pid = new PIDController(0, 0, 1, clock);
        pid.setWeights(1, 0);
        pid.calculate(0, 0);
        clock.advanceMillis(100);
        assertEquals(0, pid.calculate(0, 10), EPS);
    }

    @Test
    public void derivativeActsOnMeasurement() {
        PIDController pid = new PIDController(0, 0, 1, clock);
        pid.setWeights(1, 0);
        pid.calculate(0, 5);
        clock.advanceMillis(100);
        assertEquals(-2 / 0.1, pid.calculate(2), 1e-6);
    }

    @Test
    public void betaScalesProportionalSetpoint() {
        PIDController pid = new PIDController(1, 0, 0, clock);
        pid.setWeights(0.5, 1);
        assertEquals(5 - 1, pid.calculate(1, 10), EPS);
    }

    @Test
    public void integralAccumulatesAndIsBounded() {
        PIDController pid = new PIDController(0, 1, 0, clock);
        pid.setIntegrationBounds(-100, 100);
        pid.calculate(0, 10);
        clock.advanceMillis(500);
        assertEquals(5, pid.calculate(0), 1e-6);

        pid.setIntegrationBounds(-1, 1);
        clock.advanceMillis(500);
        assertEquals(1, pid.calculate(0), 1e-6);
    }

    @Test
    public void setSetPointBeforeFirstCalculateIsFinite() {
        PIDController pid = new PIDController(1, 0, 1, clock);
        pid.setSetPoint(3);
        assertFalse(Double.isNaN(pid.getVelocityError()));
        assertEquals(3, pid.calculate(0), EPS);
    }

    @Test
    public void atSetPointUsesUnweightedError() {
        PIDController pid = new PIDController(1, 0, 0, clock);
        pid.setWeights(0, 1);
        pid.setTolerance(0.5);
        pid.calculate(10, 10);
        assertTrue(pid.atSetPoint());
        pid.calculate(0, 10);
        assertFalse(pid.atSetPoint());
    }

    @Test
    public void feedforwardTerms() {
        Feedforward ff = new Feedforward(0.1, 0.01, 0.2);
        assertEquals(0.1 + 1 + 0.2, ff.calculate(100, 5), EPS);
        assertEquals(-0.1 + 1 + 0.2, ff.calculate(100, -5), EPS);
        assertEquals(1 + 0.2, ff.calculate(100, 0), EPS);
    }
}
