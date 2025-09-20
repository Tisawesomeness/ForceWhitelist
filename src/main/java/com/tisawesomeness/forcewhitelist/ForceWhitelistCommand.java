package com.tisawesomeness.forcewhitelist;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ForceWhitelistCommand implements CommandExecutor, TabCompleter {

    private final ForceWhitelist plugin;

    public ForceWhitelistCommand(ForceWhitelist plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "/fw <username> <uuid>");
            return true;
        }
        String name = args[0];
        UUID uuid = Utils.parseUUID(args[1]);
        if (uuid == null) {
            sender.sendMessage(ChatColor.RED + "Invalid UUID");
            return true;
        }
        try {
            if (plugin.addToWhitelist(name, uuid)) {
                sender.sendMessage("Added " + name + " to the whitelist");
            } else {
                sender.sendMessage(ChatColor.RED + "That player is already whitelisted");
            }
            return true;
        } catch (IOException e) {
            plugin.err(e);
            sender.sendMessage(ChatColor.RED + "An error occurred");
            return true;
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return args.length == 1 ? null : Collections.emptyList();
    }

}
