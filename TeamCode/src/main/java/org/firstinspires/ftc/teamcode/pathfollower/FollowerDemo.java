package org.firstinspires.ftc.teamcode.pathfollower;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import io.github.kleongf.cubelib.drive.Follower;
import io.github.kleongf.cubelib.drive.Mecanum;
import io.github.kleongf.cubelib.path.Heading;
import io.github.kleongf.cubelib.path.Path;
import io.github.kleongf.cubelib.path.Pose2d;
import io.github.kleongf.cubelib.path.Vector2d;

/**
 * Step 4. Follows one path that uses every kind of part: straight waypoints with a rounded corner,
 * a Bezier curve that faces the way it drives, and a spline that faces a point. Start the robot at
 * (24, 24) facing +x, with room around it for the path (it reaches x 84, y 72).
 */
@Autonomous(name = "4 Follower Demo", group = "Path Follower")
public class FollowerDemo extends LinearOpMode {
    @Override
    public void runOpMode() {
        Follower follower = new Follower(
                Constants.localizer(hardwareMap),
                new Mecanum(hardwareMap, Constants.DRIVE),
                Constants.FOLLOWER);
        follower.setPose(Pose2d.degrees(24, 24, 0));

        Path path = Path.from(follower.pose())
                .waypoints(6, Pose2d.degrees(48, 24, 0), Pose2d.degrees(48, 48, 90))
                .bezierTo(Heading.tangent(), new Vector2d(48, 60), new Vector2d(60, 72), new Vector2d(72, 72))
                .splineTo(Heading.facing(120, 72), new Vector2d(84, 60), new Vector2d(84, 36))
                .turnTo(0);

        telemetry.addLine("Robot at (24, 24) facing +x. Press START.");
        telemetry.update();
        waitForStart();

        follower.follow(path);
        try {
            while (opModeIsActive() && !follower.isFinished()) {
                follower.periodic();
                show(follower);
            }
            while (opModeIsActive()) {
                follower.periodic();
                show(follower);
                telemetry.addLine(follower.status() == Follower.Status.ARRIVED
                        ? "Arrived."
                        : "Gave up: " + follower.status() + ". The robot did not reach the end.");
                telemetry.update();
            }
        } finally {
            follower.stop();
        }
    }

    private void show(Follower follower) {
        telemetry.addData("status", follower.status());
        telemetry.addData("done", "%.0f%%  (part %d)", follower.completion() * 100, follower.segment());
        telemetry.addData("pose", follower.pose());
        telemetry.addData("left of path (in)", "%.2f", follower.crossTrackError());
        telemetry.addData("heading error (deg)", "%.1f", Math.toDegrees(follower.headingError()));
        telemetry.addData("to end (in)", "%.1f", follower.distanceToEnd());
        telemetry.addData("speed (in/s)", "%.1f", follower.speed());
        telemetry.addData("time (s)", "%.1f", follower.elapsedSeconds());
    }
}
