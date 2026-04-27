package com.rakku212.economy

import org.bukkit.plugin.java.JavaPlugin

class Economy : JavaPlugin() {
    lateinit var economyService: EconomyService
        private set

    override fun onEnable() {
        economyService = EconomyService(this)
        val economyCommand = EconomyCommand(this)
        getCommand("economy")?.setExecutor(economyCommand)
        getCommand("economy")?.tabCompleter = economyCommand
    }

    override fun onDisable() {
        economyService.saveAll()
    }
}
