package io.github.kleongf.cubelib.math;

import java.util.ArrayList;
import java.util.List;

/** Polygon helpers. Points are {x, y} arrays; polygons list their corners in order. */
public final class Geometry {
    private Geometry() {}

    /** Corners (counter-clockwise) of a w × h rectangle centered at (cx, cy), rotated by heading. */
    public static double[][] rectCorners(double cx, double cy, double w, double h, double heading) {
        double cos = Math.cos(heading), sin = Math.sin(heading);
        double[][] local = {{w / 2, h / 2}, {-w / 2, h / 2}, {-w / 2, -h / 2}, {w / 2, -h / 2}};
        double[][] corners = new double[4][2];
        for (int i = 0; i < 4; i++) {
            corners[i][0] = cx + local[i][0] * cos - local[i][1] * sin;
            corners[i][1] = cy + local[i][0] * sin + local[i][1] * cos;
        }
        return corners;
    }

    /** Sutherland–Hodgman clip of a convex polygon against an axis-aligned w × h rectangle. */
    public static double[][] clipToAxisRect(double[][] poly, double cx, double cy, double w, double h) {
        poly = clipHalfPlane(poly, 0, cx - w / 2, true);
        poly = clipHalfPlane(poly, 0, cx + w / 2, false);
        poly = clipHalfPlane(poly, 1, cy - h / 2, true);
        poly = clipHalfPlane(poly, 1, cy + h / 2, false);
        return poly;
    }

    /** Shoelace area, always non-negative. */
    public static double polygonArea(double[][] poly) {
        double sum = 0;
        for (int i = 0; i < poly.length; i++) {
            double[] a = poly[i], b = poly[(i + 1) % poly.length];
            sum += a[0] * b[1] - b[0] * a[1];
        }
        return Math.abs(sum) / 2;
    }

    /**
     * Intersection over union of a robot footprint and an axis-aligned zone. The robot is
     * {@code length} along its heading and {@code width} across it, centered at (rx, ry); heading 0
     * faces +x. The zone is zw × zh centered at (zcx, zcy).
     */
    public static double iou(double rx, double ry, double heading, double width, double length,
                             double zcx, double zcy, double zw, double zh) {
        double[][] robot = rectCorners(rx, ry, length, width, heading);
        double intersection = polygonArea(clipToAxisRect(robot, zcx, zcy, zw, zh));
        double union = width * length + zw * zh - intersection;
        return union <= 0 ? 0 : intersection / union;
    }

    /** Keeps the part of poly where coordinate {@code axis} is >= bound (keepAbove) or <= bound. */
    private static double[][] clipHalfPlane(double[][] poly, int axis, double bound, boolean keepAbove) {
        List<double[]> out = new ArrayList<>();
        int n = poly.length;
        for (int i = 0; i < n; i++) {
            double[] cur = poly[i];
            double[] prev = poly[(i + n - 1) % n];
            boolean curIn = keepAbove ? cur[axis] >= bound : cur[axis] <= bound;
            boolean prevIn = keepAbove ? prev[axis] >= bound : prev[axis] <= bound;
            if (curIn != prevIn) {
                double t = (bound - prev[axis]) / (cur[axis] - prev[axis]);
                out.add(new double[] {
                        prev[0] + t * (cur[0] - prev[0]),
                        prev[1] + t * (cur[1] - prev[1])
                });
            }
            if (curIn) out.add(cur);
        }
        return out.toArray(new double[0][]);
    }
}
