package org.firstinspires.ftc.teamcode.pathfollower;

import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.FORWARD;
import static com.qualcomm.robotcore.hardware.DcMotorSimple.Direction.REVERSE;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import io.github.kleongf.cubelib.drive.FollowerConfig;
import io.github.kleongf.cubelib.drive.MecanumConfig;
import io.github.kleongf.cubelib.localization.Localizer;
import io.github.kleongf.cubelib.localization.PinpointLocalizer;

/**
 * The one file a team edits. Every sample OpMode reads its robot from here.
 * Distances are in inches.
 */
public class Constants {
    /**
     * Use the names from your robot configuration. Pick each direction so that positive power
     * turns that wheel forward. DrivetrainCheck shows whether you did.
     */
    public static final MecanumConfig DRIVE = new MecanumConfig()
            .frontLeft("frontLeft", REVERSE)
            .frontRight("frontRight", FORWARD)
            .backLeft("backLeft", REVERSE)
            .backRight("backRight", FORWARD)
            .size(9.15, 10.39) // wheelbase, then track width: distance between the wheel centers
            .stopInAuto(DcMotor.ZeroPowerBehavior.FLOAT)
            .stopInTeleOp(DcMotor.ZeroPowerBehavior.BRAKE);

    /** kS, kV and kA are placeholders. FeedforwardTuner measures yours. */
    public static final FollowerConfig FOLLOWER = new FollowerConfig(1.76, 0.110, 0.0254);

    // Paths and TeleOp locks both use these gains. Tune them after kS, kV and kA.
    static {
        FOLLOWER.velocityKp = 0.2; // volts per in/s of wheel speed error
        FOLLOWER.positionKp = 5; // in/s per inch from the end of the path or from the lock
        FOLLOWER.headingKp = 5; // rad/s per rad of heading error
    }

    /** Builds your localizer. Replace the body if you use dead wheels or an OctoQuad. */
    public static Localizer localizer(HardwareMap hardwareMap) {
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        // How far left of the robot's center the forward pod is, then how far in front of it the
        // sideways pod is.
        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();
        return new PinpointLocalizer(pinpoint);
    }
}
