package io.github.kleongf.cubelib.math;

public final class MathUtil {
    private MathUtil() {}

    public static double nCr(int n, int r) {
        double num = 1;
        double denom = 1;
        for (int i = n; i > n - r; i--) num *= i;
        for (int i = 1; i <= r; i++) denom *= i;
        return num / denom;
    }

    public static double clamp(double value, double lower, double upper) {
        return Math.max(lower, Math.min(upper, value));
    }

    /** Linear interpolation from start to end, with t clamped to [0, 1]. */
    public static double lerp(double start, double end, double t) {
        return start + (end - start) * clamp(t, 0, 1);
    }

    /**
     * Inverse of {@link #lerp}: where value falls between start and end, clamped to [0, 1].
     * Returns 0 when start equals end.
     */
    public static double inverseLerp(double start, double end, double value) {
        double range = end - start;
        if (range == 0) return 0;
        return clamp((value - start) / range, 0, 1);
    }

    public static boolean epsilonEquals(double value, double expected, double epsilon) {
        return Math.abs(value - expected) <= epsilon;
    }

    /** Wraps input into [minimumInput, maximumInput]. Adapted from WPILib's MathUtil. */
    public static double inputModulus(double input, double minimumInput, double maximumInput) {
        double modulus = maximumInput - minimumInput;

        int numMax = (int) ((input - minimumInput) / modulus);
        input -= numMax * modulus;

        int numMin = (int) ((input - maximumInput) / modulus);
        input -= numMin * modulus;

        return input;
    }

    private static final double TAU = 2 * Math.PI;

    /** Wraps an angle in radians into [0, 2π). */
    public static double angleModulus(double radians) {
        double wrapped = radians % TAU;
        if (wrapped < 0) wrapped += TAU;
        return wrapped >= TAU ? 0 : wrapped; // a tiny negative input rounds up to exactly 2π
    }

    /** Wraps an angle in radians into [-π, π). */
    public static double angleModulusSigned(double radians) {
        return angleModulus(radians + Math.PI) - Math.PI;
    }

    /**
     * Signed shortest rotation from {@code from} to {@code to}, in radians within [-π, π).
     * Positive means counter-clockwise.
     */
    public static double angleDifference(double from, double to) {
        return angleModulusSigned(to - from);
    }
}
