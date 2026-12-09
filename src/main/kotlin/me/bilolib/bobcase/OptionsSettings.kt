package me.bilolib.bobcase

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.Bukkit
import java.util.Locale

object OptionsSettings {
    private val config get() = Bobcase.instance.config
    fun bool(key: String, fallback: Boolean = true) = config.getBoolean("options.$key", fallback)
    fun number(key: String, fallback: Double) = config.getDouble("options.$key", fallback).takeIf { it.isFinite() } ?: fallback
    fun text(key: String, fallback: String) = config.getString("options.$key", fallback) ?: fallback
    fun set(key: String, value: Any) {
        config.set("options.$key", value)
        Bobcase.instance.saveConfig()
    }
    fun worlds() = config.getStringList("options.worlds.allowed")
    fun allowed(world: String) = !bool("worlds.restricted", false) || world in worlds()
    fun dailyLimit() = number("security.daily-limit", 0.0).coerceIn(0.0, 100000.0).toInt()
    val sounds = linkedMapOf("stone_button" to "minecraft:block.stone_button.click_on", "pling" to "minecraft:block.note_block.pling", "lever" to "minecraft:block.lever.click", "bell" to "minecraft:block.note_block.bell", "chime" to "minecraft:block.note_block.chime", "levelup" to "minecraft:entity.player.levelup", "xp" to "minecraft:entity.experience_orb.pickup")
    fun play(player: Player, type: String, pitch: Float = 1f) {
        if (!bool("sounds.enabled")) return
        val fallback = when(type) { "tick" -> "stone_button"; "scratch" -> "lever"; else -> "pling" }
        val sound = sounds[text("sounds.$type", fallback)] ?: sounds.getValue(fallback)
        player.playSound(player.location, sound, number("sounds.volume", 1.0).coerceIn(0.0, 1.0).toFloat(), pitch)
    }
    val themes = linkedMapOf("personal" to emptyList<Material>(), "dark" to listOf(Material.BLACK_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS_PANE), "ocean" to listOf(Material.BLUE_STAINED_GLASS_PANE, Material.CYAN_STAINED_GLASS_PANE), "forest" to listOf(Material.GREEN_STAINED_GLASS_PANE, Material.LIME_STAINED_GLASS_PANE), "royal" to listOf(Material.PURPLE_STAINED_GLASS_PANE, Material.MAGENTA_STAINED_GLASS_PANE), "classic" to listOf(Material.WHITE_STAINED_GLASS_PANE))
    fun theme() = themes[text("theme.global", "personal")].orEmpty()
}

data class RewardContext(val crate: String, val style: String, val items: List<KasaEsya>) {
    fun chance(item: ItemStack): Double {
        val total = items.sumOf { ChanceMath.normalize(it.sans) }
        return if (total <= 0) 0.0 else 100 * items.filter { it.item == item }.sumOf { ChanceMath.normalize(it.sans) } / total
    }
    companion object {
        fun from(kasa: Kasa) = RewardContext(kasa.temizIsim, kasa.animasyonTuru.name, kasa.esyaListesi.map { KasaEsya(it.item.clone(), it.sans) })
    }
}
fun Player.deliverReward(context: RewardContext, item: ItemStack) {
    giveOrDrop(item)
    val label = item.itemMeta?.takeIf { it.hasDisplayName() }?.displayName ?: item.type.name
    val chance = context.chance(item)
    OptionsData.logReward(this, context, label, item.amount, chance)
    if (OptionsSettings.bool("announcements.enabled", false) && chance > 0 && chance <= OptionsSettings.number("announcements.threshold", 5.0).coerceIn(0.0, 100.0)) {
        Bukkit.broadcastMessage(LangManager.msg("options_announcement", "player" to name, "crate" to context.crate, "item" to label, "chance" to String.format(Locale.ROOT, "%.2f", chance)))
    }
}
