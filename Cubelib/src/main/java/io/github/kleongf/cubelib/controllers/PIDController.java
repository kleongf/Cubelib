package io.github.kleongf.cubelib.controllers;

import io.github.kleongf.cubelib.time.Clock;

/**
 * PID controller with setpoint weighting:
 * <pre>
 *   u = kP·(β·sp − pv) + kI·∫(sp − pv)dt + kD·d/dt(γ·sp − pv)
 * </pre>
 * β (beta) and γ (gamma) default to 1, which is a standard PID. Lower β softens the proportional
 * jump when the setpoint changes; γ = 0 removes derivative kick, so the derivative acts on the
 * measurement only. Pair with {@link Feedforward} for kS, kV and kG terms.
 *
 * <p>The time step is measured between {@link #calculate} calls. The first call after construction
 * or {@link #reset()} has no previous sample, so its integral and derivative terms are zero.
 */
public class PIDController {
    private double kP, kI, kD;
    private double beta = 1, gamma = 1;

    private double minIntegral = -1, maxIntegral = 1;
    private double positionTolerance = 0.05;
    private double velocityTolerance = Double.POSITIVE_INFINITY;

    private final Clock clock;
    private double setPoint;
    private double measuredValue;
    private boolean hasPrevious;
    private long lastNanos;
    private double prevSetPoint, prevMeasuredValue;
    private double totalError;
    private double velocityError;
    private double period;

    public PIDController(double kP, double kI, double kD) {
        this(kP, kI, kD, Clock.SYSTEM);
    }

    public PIDController(double kP, double kI, double kD, Clock clock) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.clock = clock;
    }

    /** Clears the integral and the previous sample. Gains, weights and the setpoint are kept. */
    public void reset() {
        hasPrevious = false;
        totalError = 0;
        velocityError = 0;
        period = 0;
    }

    public double calculate(double measuredValue, double setPoint) {
        this.setPoint = setPoint;
        return calculate(measuredValue);
    }

    public double calculate(double measuredValue) {
        this.measuredValue = measuredValue;
        long now = clock.nanoTime();

        double error = setPoint - measuredValue;
        double derivative = 0;
        velocityError = 0;
        period = 0;
        if (hasPrevious) {
            period = (now - lastNanos) / 1e9;
            if (period > 1e-6) {
                double weighted = gamma * setPoint - measuredValue;
                double prevWeighted = gamma * prevSetPoint - prevMeasuredValue;
                derivative = (weighted - prevWeighted) / period;
                velocityError = (error - (prevSetPoint - prevMeasuredValue)) / period;
            }
            totalError += error * period;
            totalError = Math.max(minIntegral, Math.min(maxIntegral, totalError));
        }

        hasPrevious = true;
        lastNanos = now;
        prevSetPoint = setPoint;
        prevMeasuredValue = measuredValue;

        return kP * (beta * setPoint - measuredValue) + kI * totalError + kD * derivative;
    }

    /** True when the last measured error and its rate are within tolerance. */
    public boolean atSetPoint() {
        return Math.abs(getPositionError()) <= positionTolerance
                && Math.abs(velocityError) <= velocityTolerance;
    }

    public void setTolerance(double positionTolerance) {
        setTolerance(positionTolerance, Double.POSITIVE_INFINITY);
    }

    public void setTolerance(double positionTolerance, double velocityTolerance) {
        this.positionTolerance = positionTolerance;
        this.velocityTolerance = velocityTolerance;
    }

    /** Limits the accumulated error ∫(sp − pv)dt, not the output. Defaults to [-1, 1]. */
    public void setIntegrationBounds(double minIntegral, double maxIntegral) {
        this.minIntegral = minIntegral;
        this.maxIntegral = maxIntegral;
    }

    public void setWeights(double beta, double gamma) {
        this.beta = beta;
        this.gamma = gamma;
    }

    public void setPID(double kP, double kI, double kD) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
    }

    public void setP(double kP) { this.kP = kP; }
    public void setI(double kI) { this.kI = kI; }
    public void setD(double kD) { this.kD = kD; }
    public double getP() { return kP; }
    public double getI() { return kI; }
    public double getD() { return kD; }

    public void setSetPoint(double setPoint) { this.setPoint = setPoint; }
    public double getSetPoint() { return setPoint; }

    /** Unweighted error sp − pv from the last measurement. */
    public double getPositionError() { return setPoint - measuredValue; }

    /** Rate of change of the unweighted error at the last calculate call. */
    public double getVelocityError() { return velocityError; }

    public void clearTotalError() { totalError = 0; }

    /** Seconds between the last two calculate calls. */
    public double getPeriod() { return period; }
}
