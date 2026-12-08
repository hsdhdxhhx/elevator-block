package io.github.hsdhdxhhx.elevatorblock;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class ElevatorBlockPlugin extends JavaPlugin {

    private ElevatorConfig elevatorConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.elevatorConfig = new ElevatorConfig(this);
        this.elevatorConfig.reload();

        getServer().getPluginManager().registerEvents(new ElevatorListener(this), this);

        PluginCommand command = getCommand("elevatorblock");
        if (command != null) {
            ElevatorCommand executor = new ElevatorCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    public ElevatorConfig getElevatorConfig() {
        return elevatorConfig;
    }

    public void reloadElevatorConfig() {
        reloadConfig();
        elevatorConfig.reload();
    }
}
