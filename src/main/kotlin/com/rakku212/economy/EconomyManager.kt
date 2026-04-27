package com.rakku212.economy

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.UUID

class EconomyManager(
    private val plugin: JavaPlugin,
    private val uuid: UUID
) {
    var economy: Int = 0
        private set

    private val playerFile: File
        get() = File(File(plugin.dataFolder, "players"), "$uuid.json")

    init {
        load()
    }

    fun add(num: Int): EconomyManager {
        economy = economy + num
        save()
        return this
    }

    fun remove(num: Int): EconomyManager {
        economy = economy - num
        save()
        return this
    }

    fun set(num: Int): EconomyManager {
        economy = num
        save()
        return this
    }

    fun get(): Int {
        return economy
    }

    fun save() {
        val parent = playerFile.parentFile
        if (!parent.exists()) {
            parent.mkdirs()
        }
        playerFile.writeText("""{"economy":$economy}""")
    }

    private fun load() {
        if (!plugin.dataFolder.exists()) {
            plugin.dataFolder.mkdirs()
        }
        if (!playerFile.exists()) {
            save()
            return
        }

        val content = playerFile.readText()
        val match = Regex("\"economy\"\\s*:\\s*(-?\\d+)").find(content)
        economy = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
    }
}
