package io.github.kleongf.cubelib.math;

public class Units {
    private static final double kInchesPerFoot = 12.0;
    private static final double kMetersPerInch = 0.0254;
    private static final double kSecondsPerMinute = 60;
    private static final double kMinutesPerHour = 60;
    private static final double kMillisecondsPerSecond = 1000;
    private static final double kKilogramsPerLb = 0.453592;
    public static double metersToFeet(double meters) {
        return metersToInches(meters) / kInchesPerFoot;
    }
    public static double feetToMeters(double feet) {
        return inchesToMeters(feet * kInchesPerFoot);
    }

    public static double metersToInches(double meters) {
        return meters / kMetersPerInch;
    }

    public static double inchesToMeters(double inches) {
        return inches * kMetersPerInch;
    }

    public static double degreesToRadians(double degrees) {
        return Math.toRadians(degrees);
    }
    public static double radiansToDegrees(double radians) {
        return Math.toDegrees(radians);
    }
    public static double millisecondsToSeconds(double milliseconds) {
        return milliseconds / kMillisecondsPerSecond;
    }
    public static double secondsToMilliseconds(double seconds) {
        return seconds * kMillisecondsPerSecond;
    }
    public static double kilogramsToLbs(double kilograms) {
        return kilograms / kKilogramsPerLb;
    }
    public static double lbsToKilograms(double lbs) {
        return lbs * kKilogramsPerLb;
    }
}
