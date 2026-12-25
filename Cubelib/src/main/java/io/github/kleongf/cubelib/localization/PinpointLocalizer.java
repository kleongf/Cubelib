package io.github.kleongf.cubelib.localization;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import io.github.kleongf.cubelib.drive.ChassisSpeeds;
import io.github.kleongf.cubelib.path.Pose2d;
import io.github.kleongf.cubelib.time.Clock;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

/**
 * Tracks the robot with a goBILDA Pinpoint. Set its offsets, encoder resolution and encoder
 * directions, and call resetPosAndIMU(), before the first update(). Driving forward must raise its
 * x, and driving left must raise its y.
 */
public final class PinpointLocalizer extends SensorLocalizer {
    private final GoBildaPinpointDriver pinpoint;

    public PinpointLocalizer(GoBildaPinpointDriver pinpoint) {
        this(pinpoint, Clock.SYSTEM);
    }

    PinpointLocalizer(GoBildaPinpointDriver pinpoint, Clock clock) {
        super(clock);
        this.pinpoint = pinpoint;
    }

    @Override
    public void update() {
        pinpoint.update();
        switch (pinpoint.getDeviceStatus()) {
            case NOT_READY:
            case CALIBRATING:
                restart();
                break;
            case READY:
                // Its velocity is along the axes of its x and y, not the robot's forward and left.
                track(new Pose2d(pinpoint.getPosX(DistanceUnit.INCH), pinpoint.getPosY(DistanceUnit.INCH),
                                pinpoint.getHeading(UnnormalizedAngleUnit.RADIANS)),
                        new ChassisSpeeds(pinpoint.getVelX(DistanceUnit.INCH), pinpoint.getVelY(DistanceUnit.INCH),
                                pinpoint.getHeadingVelocity(UnnormalizedAngleUnit.RADIANS)));
                break;
            default:
                // A failed read, a missing pod or a broken gyro. Skipping the reading lets the velocity go NaN.
        }
    }
}
