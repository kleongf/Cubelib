package io.github.kleongf.cubelib.math;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MathTest {
    private static final double EPS = 1e-9;

    @Test
    public void lookupTableClampsByDefault() {
        LookupTable t = new LookupTable().addData(0, 0).addData(10, 100);
        assertEquals(50, t.getValue(5), EPS);
        assertEquals(0, t.getValue(-5), EPS);
        assertEquals(100, t.getValue(20), EPS);
        assertEquals(100, t.getValue(10), EPS);
    }

    @Test
    public void lookupTableExtrapolates() {
        LookupTable t = new LookupTable(LookupTable.OutOfRange.EXTRAPOLATE)
                .addData(0, 0).addData(10, 100).addData(20, 120);
        assertEquals(-50, t.getValue(-5), EPS);
        assertEquals(140, t.getValue(30), EPS);
    }

    @Test
    public void singlePointTableReturnsThatValue() {
        LookupTable t = new LookupTable(LookupTable.OutOfRange.EXTRAPOLATE).addData(3, 7);
        assertEquals(7, t.getValue(-100), EPS);
        assertEquals(7, t.getValue(100), EPS);
    }

    @Test(expected = IllegalStateException.class)
    public void emptyTableThrows() {
        new LookupTable().getValue(0);
    }

    @Test
    public void angleDifferenceIsSignedShortestRotation() {
        assertEquals(Math.toRadians(20), MathUtil.angleDifference(Math.toRadians(350), Math.toRadians(10)), EPS);
        assertEquals(Math.toRadians(-20), MathUtil.angleDifference(Math.toRadians(10), Math.toRadians(350)), EPS);
        assertEquals(Math.toRadians(90), MathUtil.angleDifference(0, Math.toRadians(90)), EPS);
    }

    @Test
    public void angleModulusWrapsIntoZeroToTwoPi() {
        assertEquals(0, MathUtil.angleModulus(0), EPS);
        assertEquals(0, MathUtil.angleModulus(2 * Math.PI), EPS);
        assertEquals(3 * Math.PI / 2, MathUtil.angleModulus(-Math.PI / 2), EPS);
        assertEquals(Math.PI / 2, MathUtil.angleModulus(Math.PI / 2 + 6 * Math.PI), EPS);
        double tinyNegative = MathUtil.angleModulus(-1e-17);
        assertEquals(true, tinyNegative >= 0 && tinyNegative < 2 * Math.PI);
    }

    @Test
    public void angleModulusSignedWrapsIntoMinusPiToPi() {
        assertEquals(0, MathUtil.angleModulusSigned(0), EPS);
        assertEquals(-Math.PI / 2, MathUtil.angleModulusSigned(3 * Math.PI / 2), EPS);
        assertEquals(Math.PI / 2, MathUtil.angleModulusSigned(-3 * Math.PI / 2 - 4 * Math.PI), EPS);
        assertEquals(-Math.PI, MathUtil.angleModulusSigned(Math.PI), EPS);
    }

    @Test
    public void wrapReturnsHalfOpenRange() {
        assertEquals(0, MathUtil.wrap(360, 0, 360), EPS);
        assertEquals(0, MathUtil.wrap(0, 0, 360), EPS);
        assertEquals(350, MathUtil.wrap(-10, 0, 360), EPS);
        assertEquals(10, MathUtil.wrap(730, 0, 360), EPS);
        assertEquals(-170, MathUtil.wrap(190, -180, 180), EPS);
        assertEquals(-180, MathUtil.wrap(180, -180, 180), EPS);
        assertEquals(179, MathUtil.wrap(-181, -180, 180), EPS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void wrapRejectsEmptyRange() {
        MathUtil.wrap(1, 5, 5);
    }

    @Test
    public void unitConversionsRoundTrip() {
        assertEquals(0.0254, Units.inchesToMeters(1), EPS);
        assertEquals(1, Units.metersToInches(0.0254), EPS);
        assertEquals(0.3048, Units.feetToMeters(1), EPS);
        assertEquals(25.4, Units.inchesToMillimeters(1), EPS);
        assertEquals(0.45359237, Units.poundsToKilograms(1), EPS);
        assertEquals(1, Units.kilogramsToPounds(0.45359237), EPS);
        assertEquals(1.5, Units.millisecondsToSeconds(1500), EPS);
    }

    @Test
    public void inverseLerpClampsBothEnds() {
        assertEquals(0.25, MathUtil.inverseLerp(0, 4, 1), EPS);
        assertEquals(1, MathUtil.inverseLerp(0, 4, 9), EPS);
        assertEquals(0, MathUtil.inverseLerp(0, 4, -9), EPS);
        assertEquals(0.25, MathUtil.inverseLerp(4, 0, 3), EPS);
        assertEquals(0, MathUtil.inverseLerp(2, 2, 2), EPS);
    }

    @Test
    public void matrixInverseTimesSelfIsIdentity() {
        Matrix m = new Matrix(new double[][] {{4, 7}, {2, 6}});
        assertEquals(Matrix.identity(2), m.multiply(m.inverse()));
        assertEquals(10, m.determinant(), EPS);
    }

    @Test
    public void identicalBoxesHaveIouOne() {
        assertEquals(1, Geometry.iou(10, 10, 0, 4, 4, 10, 10, 4, 4), EPS);
    }

    @Test
    public void disjointBoxesHaveIouZero() {
        assertEquals(0, Geometry.iou(0, 0, 0, 4, 4, 100, 100, 4, 4), EPS);
    }

    @Test
    public void halfOverlapHasIouOneThird() {
        assertEquals(1 / 3d, Geometry.iou(2, 0, 0, 4, 4, 0, 0, 4, 4), EPS);
    }

    @Test
    public void rotatedSquareOverSameSquare() {
        double inter = 2 * (Math.sqrt(2) - 1);
        assertEquals(inter / (2 - inter), Geometry.iou(0, 0, Math.PI / 4, 1, 1, 0, 0, 1, 1), EPS);
    }

    @Test
    public void rotationChangesOverlapWithThinZone() {
        assertEquals(1, Geometry.iou(0, 0, Math.PI / 2, 2, 10, 0, 0, 2, 10), EPS);
        assertEquals(4 / 36d, Geometry.iou(0, 0, 0, 2, 10, 0, 0, 2, 10), EPS);
    }
}
