package io.github.kleongf.cubelib.robot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Runs subsystems and commands, giving each subsystem to at most one command at a time. */
public final class CommandScheduler {
    private final Set<Subsystem> subsystems = new LinkedHashSet<>();
    private final List<Command> activeCommands = new ArrayList<>();
    private final Map<Subsystem, Command> owners = new HashMap<>();

    public void register(Subsystem... subsystems) {
        for (Subsystem subsystem : subsystems) {
            this.subsystems.add(subsystem);
        }
    }

    public void init() {
        for (Subsystem subsystem : subsystems) subsystem.init();
    }

    public void start() {
        for (Subsystem subsystem : subsystems) subsystem.start();
    }

    /** Runs every subsystem's periodic once, then every active command. Call once per loop. */
    public void run() {
        for (Subsystem subsystem : subsystems) subsystem.periodic();
        for (Command command : new ArrayList<>(activeCommands)) {
            if (!activeCommands.contains(command)) continue; // cancelled earlier in this loop
            command.periodic();
            if (command.isFinished()) release(command);
        }
    }

    /** Starts the command, cancelling any running command that shares a requirement. */
    public void schedule(Command command) {
        if (activeCommands.contains(command)) return;

        Set<Command> conflicting = new LinkedHashSet<>();
        for (Subsystem subsystem : command.getRequirements()) {
            Command owner = owners.get(subsystem);
            if (owner != null) conflicting.add(owner);
        }
        for (Command owner : conflicting) cancel(owner);

        activeCommands.add(command);
        for (Subsystem subsystem : command.getRequirements()) {
            owners.put(subsystem, command);
        }
        command.start();
        if (command.isFinished()) release(command);
    }

    public void cancel(Command command) {
        if (!activeCommands.contains(command)) return;
        release(command);
        command.interrupt();
    }

    public void cancelAll() {
        for (Command command : new ArrayList<>(activeCommands)) cancel(command);
    }

    public boolean isScheduled(Command command) {
        return activeCommands.contains(command);
    }

    public boolean isBusy(Subsystem subsystem) {
        return owners.containsKey(subsystem);
    }

    private void release(Command command) {
        activeCommands.remove(command);
        owners.values().removeIf(owner -> owner == command);
    }
}
