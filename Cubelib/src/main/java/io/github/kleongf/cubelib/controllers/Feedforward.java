package io.github.kleongf.cubelib.controllers;

/**
 * Feedforward terms to add to a {@link PIDController} output:
 * <pre>
 *   u = kS·sign(error) + kV·setPoint + kG
 * </pre>
 * kS beats static friction in the direction the mechanism must move, kV scales with the setpoint
 * (for example a flywheel's target velocity), and kG holds against gravity. For an arm, set kG to
 * the holding power at horizontal and scale it yourself, e.g. {@code setG(kArm * Math.cos(angle))}.
 */
public class Feedforward {
    private double kS, kV, kG;

    public Feedforward(double kS, double kV, double kG) {
        this.kS = kS;
        this.kV = kV;
        this.kG = kG;
    }

    public double calculate(double setPoint, double error) {
        return kS * Math.signum(error) + kV * setPoint + kG;
    }

    public void setS(double kS) { this.kS = kS; }
    public void setV(double kV) { this.kV = kV; }
    public void setG(double kG) { this.kG = kG; }
    public double getS() { return kS; }
    public double getV() { return kV; }
    public double getG() { return kG; }
}
