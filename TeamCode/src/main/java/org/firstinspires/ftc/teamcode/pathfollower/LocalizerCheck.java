package org.firstinspires.ftc.teamcode.pathfollower;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.drive.ChassisSpeeds;
import io.github.kleongf.cubelib.localization.Localizer;
import io.github.kleongf.cubelib.path.Pose2d;

/**
 * Step 2. The motors stay off. Push the robot by hand and watch the numbers. Press A to set the
 * pose back to (0, 0) facing forward.
 *
 * With the robot at heading 0, pushing it forward should raise x, pushing it left should raise y,
 * and turning it counterclockwise should raise heading.
 */
@TeleOp(name = "2 Localizer Check", group = "Path Follower")
public class LocalizerCheck extends LinearOpMode {
    @Override
    public void runOpMode() {
        Localizer localizer = Constants.localizer(hardwareMap);
        localizer.setPose(new Pose2d(0, 0, 0));

        telemetry.addLine("Press START, then push the robot by hand. The motors stay off.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) localizer.setPose(new Pose2d(0, 0, 0));
            localizer.update();
            Pose2d pose = localizer.pose();
            ChassisSpeeds field = localizer.fieldVelocity();
            ChassisSpeeds robot = field.fieldToRobot(pose.heading);

            telemetry.addLine("Press A to reset to (0, 0) at heading 0.");
            telemetry.addData("x (in)", "%.2f", pose.x);
            telemetry.addData("y (in)", "%.2f", pose.y);
            telemetry.addData("heading (deg)", "%.1f", Math.toDegrees(pose.heading));
            telemetry.addData("field velocity (in/s)", "x %.1f, y %.1f", field.vx, field.vy);
            telemetry.addData("robot velocity (in/s)", "forward %.1f, left %.1f", robot.vx, robot.vy);
            telemetry.addData("turn rate (deg/s)", "%.1f", Math.toDegrees(field.omega));
            telemetry.addLine("At heading 0: push forward and x goes up. Push left and y goes up.");
            telemetry.addLine("Turn counterclockwise and heading goes up.");
            telemetry.update();
        }
    }
}
