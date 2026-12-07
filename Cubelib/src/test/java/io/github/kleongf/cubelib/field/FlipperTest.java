package io.github.kleongf.cubelib.field;

import static org.junit.Assert.assertEquals;

import io.github.kleongf.cubelib.math.MathUtil;

import org.junit.Test;

public class FlipperTest {
    private static final double EPS = 1e-9;

    @Test
    public void mirrorXFlipsXAndReflectsHeading() {
        Flipper f = Flipper.mirrorX(144);
        assertEquals(134, f.flipX(10), EPS);
        assertEquals(20, f.flipY(20), EPS);
        assertEquals(Math.PI, f.flipHeading(0), EPS); // facing +x now faces -x
        assertEquals(Math.PI / 2, f.flipHeading(Math.PI / 2), EPS); // facing +y unchanged
    }

    @Test
    public void mirrorYFlipsYAndNegatesHeading() {
        Flipper f = Flipper.mirrorY(144);
        assertEquals(10, f.flipX(10), EPS);
        assertEquals(124, f.flipY(20), EPS);
        assertEquals(7 * Math.PI / 4, f.flipHeading(Math.PI / 4), EPS);
    }

    @Test
    public void rotate180FlipsBothAndTurnsAround() {
        Flipper f = Flipper.rotate180(144, 144);
        assertEquals(134, f.flipX(10), EPS);
        assertEquals(124, f.flipY(20), EPS);
        assertEquals(3 * Math.PI / 2, f.flipHeading(Math.PI / 2), EPS);
    }

    @Test
    public void flippingTwiceReturnsTheOriginal() {
        for (Flipper f : new Flipper[] {Flipper.mirrorX(144), Flipper.mirrorY(144), Flipper.rotate180(144, 144)}) {
            double h = 0.7;
            assertEquals(37, f.flipX(f.flipX(37)), EPS);
            assertEquals(81, f.flipY(f.flipY(81)), EPS);
            assertEquals(0, MathUtil.angleDifference(h, f.flipHeading(f.flipHeading(h))), EPS);
        }
    }
}
