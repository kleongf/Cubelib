package io.github.kleongf.cubelib.field;

import io.github.kleongf.cubelib.math.MathUtil;

/**
 * Maps a pose on one alliance's side of the field to the matching pose on the other side. The
 * symmetry changes by season, so each season picks a factory or implements its own. Flipping twice
 * returns the original pose.
 *
 * <p>Works on plain numbers so it fits any pose type, for example with Pedro Pathing:
 * <pre>{@code
 * Flipper flipper = Flipper.mirrorX(144);
 * Pose blue = new Pose(flipper.flipX(red.getX()), flipper.flipY(red.getY()),
 *         flipper.flipHeading(red.getHeading()));
 * }</pre>
 * Headings are in radians and come back wrapped to [0, 2π), like Pedro Pathing headings.
 */
public interface Flipper {
    double flipX(double x);

    double flipY(double y);

    double flipHeading(double heading);

    /** Mirror across the vertical line x = fieldWidth / 2. */
    static Flipper mirrorX(double fieldWidth) {
        return new Flipper() {
            @Override public double flipX(double x) { return fieldWidth - x; }
            @Override public double flipY(double y) { return y; }
            @Override public double flipHeading(double heading) { return MathUtil.angleModulus(Math.PI - heading); }
        };
    }

    /** Mirror across the horizontal line y = fieldLength / 2. */
    static Flipper mirrorY(double fieldLength) {
        return new Flipper() {
            @Override public double flipX(double x) { return x; }
            @Override public double flipY(double y) { return fieldLength - y; }
            @Override public double flipHeading(double heading) { return MathUtil.angleModulus(-heading); }
        };
    }

    /** Rotate 180° about the field center. */
    static Flipper rotate180(double fieldWidth, double fieldLength) {
        return new Flipper() {
            @Override public double flipX(double x) { return fieldWidth - x; }
            @Override public double flipY(double y) { return fieldLength - y; }
            @Override public double flipHeading(double heading) { return MathUtil.angleModulus(heading + Math.PI); }
        };
    }
}
