package io.github.kleongf.cubelib.math;

/** Unit conversions. Constants are exact by definition except {@link #KILOGRAMS_PER_POUND}. */
public final class Units {
    private Units() {}

    public static final double MILLIMETERS_PER_INCH = 25.4;
    public static final double INCHES_PER_FOOT = 12;
    public static final double KILOGRAMS_PER_POUND = 0.45359237;

    // Length

    public static double inchesToMillimeters(double inches) {
        return inches * MILLIMETERS_PER_INCH;
    }

    public static double millimetersToInches(double millimeters) {
        return millimeters / MILLIMETERS_PER_INCH;
    }

    public static double inchesToMeters(double inches) {
        return inchesToMillimeters(inches) / 1000;
    }

    public static double metersToInches(double meters) {
        return millimetersToInches(meters * 1000);
    }

    public static double feetToMeters(double feet) {
        return inchesToMeters(feet * INCHES_PER_FOOT);
    }

    public static double metersToFeet(double meters) {
        return metersToInches(meters) / INCHES_PER_FOOT;
    }

    // Angle

    public static double degreesToRadians(double degrees) {
        return Math.toRadians(degrees);
    }

    public static double radiansToDegrees(double radians) {
        return Math.toDegrees(radians);
    }

    // Time

    public static double secondsToMilliseconds(double seconds) {
        return seconds * 1000;
    }

    public static double millisecondsToSeconds(double milliseconds) {
        return milliseconds / 1000;
    }

    // Mass

    public static double poundsToKilograms(double pounds) {
        return pounds * KILOGRAMS_PER_POUND;
    }

    public static double kilogramsToPounds(double kilograms) {
        return kilograms / KILOGRAMS_PER_POUND;
    }
}
