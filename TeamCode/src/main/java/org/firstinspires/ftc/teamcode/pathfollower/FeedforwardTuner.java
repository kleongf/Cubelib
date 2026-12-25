package org.firstinspires.ftc.teamcode.pathfollower;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.drive.ChassisSpeeds;
import io.github.kleongf.cubelib.drive.FeedforwardFit;
import io.github.kleongf.cubelib.drive.Mecanum;
import io.github.kleongf.cubelib.localization.Localizer;
import io.github.kleongf.cubelib.path.Pose2d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Step 3. Measures kS, kV and kA by driving straight forward and backward. Run four tests in
 * order: a slow voltage ramp forward and back, then a voltage step forward and back.
 *
 * HOLD A to run a test. Letting go stops the robot and throws that test away. A test also stops
 * by itself after MAX_DISTANCE_INCHES or MAX_SECONDS, or when the localizer has no data. Clear 8
 * feet in front of the robot, because it needs room to stop. Each backward test brings it back near
 * where the forward test started.
 */
@TeleOp(name = "3 Feedforward Tuner", group = "Path Follower")
public class FeedforwardTuner extends LinearOpMode {
    /** Slow, so the ramp's own acceleration pushes kS up as little as possible. */
    public static double RAMP_VOLTS_PER_S = 1.5;
    public static double STEP_VOLTS = 6;
    public static double MAX_VOLTS = 9;
    public static double MAX_DISTANCE_INCHES = 47;
    /** A backstop. MAX_DISTANCE_INCHES normally ends a test first. */
    public static double MAX_SECONDS = 6;
    /** Samples slower than this, in inches per second, are left out of the fit. */
    public static double MIN_SPEED = 2;

    private static final String[] TEST_NAMES = {
            "ramp forward", "ramp backward", "step forward", "step backward"};

    private Mecanum drive;
    private Localizer localizer;

    @Override
    public void runOpMode() {
        drive = new Mecanum(hardwareMap, Constants.DRIVE);
        localizer = Constants.localizer(hardwareMap);
        localizer.setPose(new Pose2d(0, 0, 0));
        FeedforwardFit fit = new FeedforwardFit(MIN_SPEED);
        int test = 0;

        telemetry.addLine("Clear space in front of the robot. Press START.");
        telemetry.update();
        waitForStart();

        try {
            while (opModeIsActive() && test < TEST_NAMES.length) {
                localizer.update();
                telemetry.addLine("Next: " + TEST_NAMES[test] + " (" + (test + 1) + " of " + TEST_NAMES.length + ")");
                telemetry.addLine("Hold A to run it. Let go to stop.");
                if (!hasData()) telemetry.addLine("The localizer has no data. Go back to 2 Localizer Check.");
                telemetry.update();

                if (gamepad1.a) {
                    boolean finished = runTest(fit, test);
                    stopMotors();
                    if (finished) test++;
                    while (opModeIsActive() && gamepad1.a) idle();
                    sleep(700);
                }
            }
            String result = test == TEST_NAMES.length ? report(fit) : "";
            while (opModeIsActive()) {
                telemetry.addLine("Done. Copy this into Constants:");
                telemetry.addLine(result);
                telemetry.update();
            }
        } finally {
            stopMotors();
        }
    }

    private boolean runTest(FeedforwardFit fit, int kind) {
        double sign = kind % 2 == 0 ? 1 : -1;
        boolean ramp = kind < 2;
        localizer.update();
        Pose2d start = localizer.pose();
        long startNanos = System.nanoTime();
        List<double[]> samples = new ArrayList<>();

        while (opModeIsActive() && gamepad1.a) {
            localizer.update();
            double seconds = (System.nanoTime() - startNanos) * 1e-9;
            double volts = ramp ? RAMP_VOLTS_PER_S * seconds : STEP_VOLTS;
            if (!hasData()) return false;
            Pose2d pose = localizer.pose();
            double distance = pose.distanceTo(start);
            if (seconds > MAX_SECONDS || volts > MAX_VOLTS || distance > MAX_DISTANCE_INCHES) {
                return record(fit, samples, ramp);
            }
            double battery = drive.batteryVolts();
            // A motor's power cannot pass 1, so on a low battery the volts it gets are less than asked.
            double power = sign * Math.min(1, volts / battery);
            double forwardSpeed = localizer.fieldVelocity().fieldToRobot(pose.heading).vx;
            samples.add(new double[]{seconds, power * battery, forwardSpeed});
            drive.setPowers(new double[]{power, power, power, power});
            telemetry.addData("running", TEST_NAMES[kind]);
            telemetry.addData("seconds", "%.1f", seconds);
            telemetry.addData("distance (in)", "%.1f of %.0f", distance, MAX_DISTANCE_INCHES);
            telemetry.addData("speed (in/s)", "%.1f", forwardSpeed);
            telemetry.update();
        }
        return false;
    }

    /** Without data the distance never grows, so nothing would stop the robot at MAX_DISTANCE_INCHES. */
    private boolean hasData() {
        Pose2d pose = localizer.pose();
        ChassisSpeeds velocity = localizer.fieldVelocity();
        return !Double.isNaN(pose.x + pose.y + pose.heading + velocity.vx + velocity.vy);
    }

    private static boolean record(FeedforwardFit fit, List<double[]> samples, boolean ramp) {
        double[] seconds = new double[samples.size()];
        double[] volts = new double[samples.size()];
        double[] speed = new double[samples.size()];
        for (int i = 0; i < samples.size(); i++) {
            seconds[i] = samples.get(i)[0];
            volts[i] = samples.get(i)[1];
            speed[i] = samples.get(i)[2];
        }
        if (ramp) fit.addQuasistaticRun(seconds, volts, speed);
        else fit.addDynamicRun(seconds, volts, speed);
        return true;
    }

    private void stopMotors() {
        drive.setPowers(new double[4]);
    }

    private static String report(FeedforwardFit fit) {
        FeedforwardFit.Result result = fit.solve();
        if (result == null || result.kV <= 0 || result.kA <= 0) {
            return "No fit. Check that the robot drove straight, and that speed went up with the volts.";
        }
        return String.format(Locale.US, "new FollowerConfig(%.3f, %.5f, %.5f)  // R2 %.3f, %d samples",
                result.kS, result.kV, result.kA, result.rSquared, fit.count());
    }
}
