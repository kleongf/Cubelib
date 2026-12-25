package io.github.kleongf.cubelib.path;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A route for the robot, built part by part. Each part is a {@link Curve} and a {@link Heading}
 * rule. A path is only geometry and never changes, so it can be kept in a constant and reused.
 *
 * <p>The robot drives through the joins between parts, and stops only to turn in place or to
 * reverse. If a part's heading rule does not start at the heading the last part ended with, the
 * robot turns to it over the first foot. Call {@link #turnTo} first to turn in place instead.
 */
public final class Path {
    private static final double SPACING = 1;
    private static final double SAME_POINT = 0.04;
    private static final double HEADING_BLEND = 12;
    private static final double DIRECTION_STEP = 1e-4;

    /** One curve, sampled evenly by distance. A single pose is a turn in place. */
    public static final class Segment {
        /** Which call on Path added this, counting from 0. One waypoints() call adds several segments. */
        public final int index;
        public final List<Pose2d> poses;
        /** True when the robot has to be at rest before it starts this segment. */
        public final boolean fromRest;
        private final double endDirection;

        private Segment(int index, List<Pose2d> poses, boolean fromRest, double endDirection) {
            this.index = index;
            this.poses = Collections.unmodifiableList(poses);
            this.fromRest = fromRest;
            this.endDirection = endDirection;
        }

        private boolean turnsInPlace() {
            return poses.size() == 1;
        }
    }

    private final Pose2d start;
    private final List<Segment> segments;

    private Path(Pose2d start, List<Segment> segments) {
        this.start = start;
        this.segments = Collections.unmodifiableList(segments);
    }

    /** An empty path. Following it holds the start pose. */
    public static Path from(Pose2d start) {
        return new Path(start, new ArrayList<>());
    }

    /** Adds any curve. It has to start where the path ends. */
    public Path then(Curve curve, Heading heading) {
        return append(curve, heading, nextIndex());
    }

    public Path lineTo(Heading heading, Vector2d end) {
        return then(Curve.line(end().position(), end), heading);
    }

    /** Adds a Bezier curve that starts at the end of the path, ends at the last point and is pulled toward the others. */
    public Path bezierTo(Heading heading, Vector2d... controlPoints) {
        return then(Curve.bezier(fromEnd(controlPoints)), heading);
    }

    /** Adds a smooth curve through every point. It keeps the path's direction, unless that means turning back. */
    public Path splineTo(Heading heading, Vector2d... points) {
        double direction = points[0].minus(end().position()).angle();
        if (!segments.isEmpty() && !last().turnsInPlace() && !reverses(last().endDirection, direction)) {
            direction = last().endDirection;
        }
        return then(Curve.spline(direction, fromEnd(points)), heading);
    }

    /** Turns in place, the short way around, to a heading in radians. */
    public Path turnTo(double heading) {
        Vector2d here = end().position();
        return then(t -> here, Heading.linearTo(heading));
    }

    /**
     * Adds straight lines through the points, turning evenly between their headings. Each corner is
     * rounded, starting up to cornerCut inches before it. Repeat a point with a new heading to turn
     * in place there.
     */
    public Path waypoints(double cornerCut, Pose2d... points) {
        int index = nextIndex();
        Path path = this;
        for (int i = 0; i < points.length; i++) {
            Pose2d before = i == 0 ? end() : points[i - 1];
            Pose2d corner = points[i];
            Pose2d after = points[Math.min(i + 1, points.length - 1)];
            double cut = Math.min(cornerCut, Math.min(before.distanceTo(corner), corner.distanceTo(after)) / 2);
            if (cut < SAME_POINT || reverses(direction(before, corner), direction(corner, after))) {
                path = path.append(Curve.line(path.end().position(), corner.position()),
                        Heading.linearTo(corner.heading), index);
                continue;
            }
            Pose2d in = lerp(corner, before, cut / corner.distanceTo(before));
            Pose2d out = lerp(corner, after, cut / corner.distanceTo(after));
            if (path.end().distanceTo(in) >= SAME_POINT) {
                path = path.append(Curve.line(path.end().position(), in.position()),
                        Heading.linearTo(in.heading), index);
            }
            path = path.append(Curve.bezier(in.position(), corner.position(), out.position()),
                    (s, start, onPath) -> s < 0.5 ? lerp(in, corner, 2 * s).heading : lerp(corner, out, 2 * s - 1).heading,
                    index);
        }
        return path;
    }

    public Pose2d start() {
        return start;
    }

    public Pose2d end() {
        return segments.isEmpty() ? start : last().poses.get(last().poses.size() - 1);
    }

    /** The parts of this path, for example to draw them. */
    public List<Segment> segments() {
        return segments;
    }

    private Path append(Curve curve, Heading rule, int index) {
        Pose2d from = end();
        if (!(curve.at(0).distanceTo(from.position()) <= SAME_POINT)) {
            throw new IllegalArgumentException("The path ends at " + from + " but the next curve starts at " + curve.at(0));
        }
        double[] distance = distances(curve);
        double length = distance[distance.length - 1];
        boolean moves = length >= SAME_POINT;
        int steps = moves ? (int) Math.ceil(length / SPACING) : 0;

        List<Pose2d> poses = new ArrayList<>(steps + 1);
        double startDirection = 0;
        double direction = from.heading;
        double headingJump = 0;
        int cell = 0;
        for (int k = 0; k <= steps; k++) {
            double s = k == steps ? 1 : (double) k / steps;
            while (cell < distance.length - 2 && distance[cell + 1] < s * length) cell++;
            double cellLength = distance[cell + 1] - distance[cell];
            double intoCell = cellLength > 0 ? (s * length - distance[cell]) / cellLength : 0;
            double t = s == 1 ? 1 : (cell + intoCell) / (distance.length - 1);

            Vector2d point = curve.at(t);
            Vector2d travel = curve.at(Math.min(1, t + DIRECTION_STEP)).minus(curve.at(Math.max(0, t - DIRECTION_STEP)));
            if (moves && travel.norm() > 0) direction = travel.angle();
            double heading = rule.at(s, from.heading, new Pose2d(point.x, point.y, direction));
            if (k == 0) {
                startDirection = direction;
                headingJump = moves ? Heading.turn(heading, from.heading) : 0;
            }
            double blendLeft = moves ? Math.max(0, 1 - s * length / Math.min(HEADING_BLEND, length)) : 0;
            poses.add(new Pose2d(point.x, point.y, heading + headingJump * blendLeft));
        }

        boolean fromRest = segments.isEmpty() || !moves || last().turnsInPlace()
                || reverses(last().endDirection, startDirection);
        List<Segment> all = new ArrayList<>(segments);
        all.add(new Segment(index, poses, fromRest, direction));
        return new Path(start, all);
    }

    /** Distance along the curve at evenly spaced t, with enough steps that more would not change the length. */
    private static double[] distances(Curve curve) {
        double[] coarse = distances(curve, 32);
        while (true) {
            double[] fine = distances(curve, 2 * (coarse.length - 1));
            double length = fine[fine.length - 1];
            if (!(length - coarse[coarse.length - 1] > 1e-4 * length) || fine.length > 8192) return fine;
            coarse = fine;
        }
    }

    private static double[] distances(Curve curve, int steps) {
        double[] distance = new double[steps + 1];
        Vector2d last = curve.at(0);
        for (int i = 1; i <= steps; i++) {
            Vector2d next = curve.at((double) i / steps);
            distance[i] = distance[i - 1] + last.distanceTo(next);
            last = next;
        }
        return distance;
    }

    private Segment last() {
        return segments.get(segments.size() - 1);
    }

    private int nextIndex() {
        return segments.isEmpty() ? 0 : last().index + 1;
    }

    private Vector2d[] fromEnd(Vector2d[] points) {
        Vector2d[] all = new Vector2d[points.length + 1];
        all[0] = end().position();
        System.arraycopy(points, 0, all, 1, points.length);
        return all;
    }

    private static double direction(Pose2d from, Pose2d to) {
        return to.position().minus(from.position()).angle();
    }

    /** True for a turn of more than 90 degrees. A square corner is not a reversal, rounding error included. */
    private static boolean reverses(double directionIn, double directionOut) {
        return Math.cos(directionOut - directionIn) < -1e-6;
    }

    private static Pose2d lerp(Pose2d from, Pose2d to, double t) {
        return new Pose2d(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t,
                from.heading + Heading.turn(from.heading, to.heading) * t);
    }
}
