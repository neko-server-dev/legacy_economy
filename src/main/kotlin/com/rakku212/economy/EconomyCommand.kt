package com.rakku212.economy

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class EconomyCommand(private val plugin: Economy) : CommandExecutor, TabCompleter {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            if (sender !is Player) {
                sender.sendMessage("Usage: /economy <give|take|set|show>")
                return true
            }
            val balance = plugin.economyService.get(sender.uniqueId).get()
            sender.sendMessage("Your balance: $balance")
            return true
        }

        return when (args[0].lowercase()) {
            "show" -> handleShow(sender, args)
            "give" -> handleUpdate(sender, args, "give")
            "take" -> handleUpdate(sender, args, "take")
            "set" -> handleUpdate(sender, args, "set")
            else -> {
                sender.sendMessage("Unknown subcommand. Usage: /economy <give|take|set|show>")
                true
            }
        }
    }

    private fun handleShow(sender: CommandSender, args: Array<out String>): Boolean {
        if (args.size == 1) {
            if (sender !is Player) {
                sender.sendMessage("From console, use: /economy show <player>")
                return true
            }
            val balance = plugin.economyService.get(sender.uniqueId).get()
            sender.sendMessage("Your balance: $balance")
            return true
        }

        val target = Bukkit.getPlayerExact(args[1])
        if (target == null) {
            sender.sendMessage("Player not found: ${args[1]}")
            return true
        }

        val balance = plugin.economyService.get(target.uniqueId).get()
        sender.sendMessage("${target.name}'s balance: $balance")
        return true
    }

    private fun handleUpdate(sender: CommandSender, args: Array<out String>, type: String): Boolean {
        if (!sender.isOp) {
            return true
        }

        if (args.size < 3) {
            sender.sendMessage("Usage: /economy $type <player> <amount>")
            return true
        }

        val target = Bukkit.getPlayerExact(args[1])
        if (target == null) {
            sender.sendMessage("Player not found: ${args[1]}")
            return true
        }

        val amount = args[2].toIntOrNull()
        if (amount == null) {
            sender.sendMessage("Amount must be an integer.")
            return true
        }

        if (amount < 0) {
            sender.sendMessage("Amount must be 0 or greater.")
            return true
        }

        val manager = plugin.economyService.get(target.uniqueId)
        when (type) {
            "give" -> manager.add(amount)
            "take" -> manager.remove(amount)
            "set" -> manager.set(amount)
        }

        sender.sendMessage("${target.name}'s balance is now ${manager.get()}.")
        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): MutableList<String> {
        if (args.size == 1) {
            return mutableListOf("give", "take", "set", "show")
                .filter { it.startsWith(args[0], ignoreCase = true) }
                .toMutableList()
        }

        if (args.size == 2 && args[0].lowercase() in setOf("give", "take", "set", "show")) {
            return Bukkit.getOnlinePlayers()
                .mapNotNull { it.name }
                .filter { it.startsWith(args[1], ignoreCase = true) }
                .toMutableList()
        }

        return mutableListOf()
    }
}
