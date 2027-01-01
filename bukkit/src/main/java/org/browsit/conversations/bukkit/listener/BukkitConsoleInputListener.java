package org.browsit.conversations.bukkit.listener;

import org.browsit.conversations.bukkit.BukkitConversations;

import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class BukkitConsoleInputListener implements Listener {

    private final JavaPlugin plugin;

    public BukkitConsoleInputListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onServerCommand(ServerCommandEvent event) {
        if (!plugin.isEnabled() || event.isCancelled()
                || !(event.getSender() instanceof ConsoleCommandSender)) {
            return;
        }
        if (BukkitConversations.handleConsoleInput(event.getCommand())) {
            event.setCancelled(true);
        }
    }
}
