package io.github.kleongf.cubelib.robot;

/**
 * Base class for a robot. Register subsystems in the constructor, then call {@link #init()},
 * {@link #start()} and {@link #periodic()} from the OpMode. Each registered subsystem gets every
 * call exactly once; overrides must call {@code super}.
 */
public abstract class Robot {
    private final CommandScheduler scheduler = new CommandScheduler();

    protected final void register(Subsystem... subsystems) {
        scheduler.register(subsystems);
    }

    public void init() {
        scheduler.init();
    }

    public void start() {
        scheduler.start();
    }

    public void periodic() {
        scheduler.run();
    }

    public void schedule(Command command) {
        scheduler.schedule(command);
    }

    public void cancel(Command command) {
        scheduler.cancel(command);
    }

    public void cancelAll() {
        scheduler.cancelAll();
    }

    public CommandScheduler getScheduler() {
        return scheduler;
    }
}
