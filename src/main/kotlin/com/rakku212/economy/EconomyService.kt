package com.rakku212.economy

import org.bukkit.plugin.java.JavaPlugin
import java.util.UUID

class EconomyService(private val plugin: JavaPlugin) {
    private val cache = mutableMapOf<UUID, EconomyManager>()

    fun get(uuid: UUID): EconomyManager {
        return cache.getOrPut(uuid) {
            EconomyManager(plugin, uuid)
        }
    }

    fun saveAll() {
        cache.values.forEach(EconomyManager::save)
    }
}
