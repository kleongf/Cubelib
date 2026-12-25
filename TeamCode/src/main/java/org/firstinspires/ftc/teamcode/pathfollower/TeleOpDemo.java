package org.firstinspires.ftc.teamcode.pathfollower;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.drive.Follower;
import io.github.kleongf.cubelib.drive.Mecanum;
import io.github.kleongf.cubelib.path.Pose2d;

/**
 * Step 5. The sticks drive field-centric. A, X and Y lock the heading, x or y where the robot is
 * now, and unlock it again. Hold B to drive back to the start. Start the robot at (24, 24) facing +x.
 */
@TeleOp(name = "5 TeleOp Demo", group = "Path Follower")
public class TeleOpDemo extends LinearOpMode {
    /** The way the driver faces, in radians: 0 looks along +x and Math.PI looks along -x. */
    public static double DRIVER_HEADING = 0;

    private static final Pose2d START = Pose2d.degrees(24, 24, 0);

    @Override
    public void runOpMode() {
        Follower follower = new Follower(
                Constants.localizer(hardwareMap),
                new Mecanum(hardwareMap, Constants.DRIVE),
                Constants.FOLLOWER);
        follower.setPose(START);

        telemetry.addLine("Robot at (24, 24) facing +x. Press START.");
        telemetry.update();
        waitForStart();

        try {
            while (opModeIsActive()) {
                Pose2d pose = follower.pose();
                if (gamepad1.aWasPressed()) {
                    if (follower.headingLocked()) follower.unlockHeading();
                    else follower.lockHeading(pose.heading);
                }
                if (gamepad1.xWasPressed()) {
                    if (follower.xLocked()) follower.unlockX();
                    else follower.lockX(pose.x);
                }
                if (gamepad1.yWasPressed()) {
                    if (follower.yLocked()) follower.unlockY();
                    else follower.lockY(pose.y);
                }

                if (gamepad1.bWasPressed()) {
                    follower.hold(START);
                } else if (!gamepad1.b) {
                    follower.driveFieldCentric(
                            -gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x, DRIVER_HEADING);
                }
                follower.periodic();

                telemetry.addData("pose", pose);
                telemetry.addData("A heading", follower.headingLocked() ? "LOCKED" : "free");
                telemetry.addData("X x", follower.xLocked() ? "LOCKED" : "free");
                telemetry.addData("Y y", follower.yLocked() ? "LOCKED" : "free");
                telemetry.addData("at locks", follower.atLocks());
                telemetry.addData("B drive to start", follower.status());
                telemetry.update();
            }
        } finally {
            follower.stop();
        }
    }
}
