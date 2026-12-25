package org.firstinspires.ftc.teamcode.pathfollower;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import io.github.kleongf.cubelib.drive.Mecanum;
import io.github.kleongf.cubelib.drive.MecanumConfig;

/**
 * Step 1. Put the robot on blocks so the wheels are off the ground. Hold a button to spin one
 * wheel. Each wheel should spin forward, and the one named on screen should be the one that moves.
 */
@TeleOp(name = "1 Drivetrain Check", group = "Path Follower")
public class DrivetrainCheck extends LinearOpMode {
    public static double POWER = 0.3;

    @Override
    public void runOpMode() {
        MecanumConfig config = Constants.DRIVE;
        Mecanum drive = new Mecanum(hardwareMap, config);
        MecanumConfig.Motor[] motors = {config.frontLeft, config.frontRight, config.backLeft, config.backRight};
        String[] labels = {"front left", "front right", "back left", "back right"};
        String[] buttons = {"X", "Y", "A", "B"};

        telemetry.addLine("Robot on blocks. Hold a button to spin one wheel.");
        telemetry.update();
        waitForStart();

        try {
            while (opModeIsActive()) {
                boolean[] held = {gamepad1.x, gamepad1.y, gamepad1.a, gamepad1.b};
                double[] powers = new double[4];
                for (int i = 0; i < 4; i++) {
                    powers[i] = held[i] ? POWER : 0;
                    telemetry.addData(buttons[i] + ": " + labels[i],
                            "\"%s\" %s %s", motors[i].name, motors[i].direction, held[i] ? "SPINNING" : "stopped");
                }
                drive.setPowers(powers);
                telemetry.addLine("The top of the spinning wheel should move toward the front of the robot.");
                telemetry.addLine("Wrong wheel: fix the name in Constants. Spins backward: flip its direction.");
                telemetry.update();
            }
        } finally {
            drive.setPowers(new double[4]);
        }
    }
}
