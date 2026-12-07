package io.github.kleongf.cubelib.robot;

/**
 * A mechanism a {@link Command} can require. Register it with {@link Robot#register} so the robot
 * calls each lifecycle method exactly once.
 */
public interface Subsystem {
    default void init() {}

    default void start() {}

    default void periodic() {}
}
