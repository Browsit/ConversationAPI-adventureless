package org.browsit.conversations.bukkit;

import org.browsit.conversations.api.Conversations;
import org.browsit.conversations.api.provider.ConversationsProvider;
import org.browsit.conversations.bukkit.action.BukkitConversationsForwarder;
import org.browsit.conversations.bukkit.listener.BukkitConsoleInputListener;
import org.browsit.conversations.impl.audience.ConversationAudienceImpl;
import org.browsit.conversations.impl.provider.ConversationsProviderImpl;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * @author Illusion
 * created on 2/16/2023
 * <p>
 * Bukkit wrapper for {@link Conversations}.
 */
public class BukkitConversations {

    private static boolean initialized;

    /**
     * Initializes the Conversations API.
     */
    public static void init(JavaPlugin plugin) {
        if (initialized) throw new IllegalStateException("ConversationsAPI (Bukkit) already initialized");
        ConversationsProvider provider = ConversationsProviderImpl.create(userId -> new ConversationAudienceImpl(userId, message -> {
            if (Conversations.isConsole(userId)) {
                Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }
            Player player = plugin.getServer().getPlayer(userId);
            if (player != null) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            }
        }));
        init(plugin, provider);
    }

    public static void init(JavaPlugin plugin, ConversationsProvider provider) {
        if (initialized) throw new IllegalStateException("ConversationsAPI (Bukkit) already initialized");
        Conversations.init(provider);
        new BukkitConversationsForwarder().register(plugin);
        plugin.getServer().getPluginManager().registerEvents(new BukkitConsoleInputListener(plugin), plugin);
        initialized = true;
    }

    public static boolean handleConsoleInput(String rawInput) {
        return Conversations.handleConsoleInput(rawInput, BukkitConversations::isCommand);
    }

    private static boolean isCommand(String root) {
        return Bukkit.getServer().getPluginCommand(root) != null;
    }

    /**
     * Cleans up the Conversations API.
     */
    public static void cleanUp() {
        if (!initialized) throw new IllegalStateException("ConversationsAPI (Bukkit) not initialized");
        Conversations.cleanUp();
    }
}
