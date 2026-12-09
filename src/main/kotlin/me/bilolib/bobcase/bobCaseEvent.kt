package me.bilolib.bobcase

import org.bukkit.ChatColor
import org.bukkit.NamespacedKey
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

object BobCaseEvent : Listener {
    @EventHandler fun onMobDeath(event: EntityDeathEvent) {
        if (event.entity.killer == null || !OptionsSettings.bool("advanced.mob-drops") || !OptionsSettings.allowed(event.entity.world.name)) return
        val target = event.entity.type.name
        for (kasa in Bobcase.kasalar.values) {
            if (target in kasa.dusurmeMobList && ChanceMath.roll(kasa.dusurmeMobSanslari[target] ?: 1.0)) {
                caseItem(kasa)?.let { event.entity.world.dropItemNaturally(event.entity.location, it) }
            }
        }
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBlockBreak(event: BlockBreakEvent) {
        if (!OptionsSettings.bool("advanced.block-drops") || !OptionsSettings.allowed(event.block.world.name)) return
        if (event.player.gameMode == org.bukkit.GameMode.CREATIVE || !event.isDropItems) return
        val target = event.block.type.name
        for (kasa in Bobcase.kasalar.values) {
            if (target in kasa.dusurmeBlockList && ChanceMath.roll(kasa.dusurmeBlockSanslari[target] ?: 1.0)) {
                caseItem(kasa)?.let { event.block.world.dropItemNaturally(event.block.location, it) }
            }
        }
    }
    fun caseItem(kasa: Kasa): ItemStack? {
        val item = kasa.gorunumItem.clone().apply { amount = 1 }
        val meta = item.itemMeta ?: return null
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', kasa.renkliIsim))
        meta.lore = listOf(LangManager.msg("case_item_open_lore"))
        meta.persistentDataContainer.set(NamespacedKey(Bobcase.instance, "kasa"), PersistentDataType.STRING, kasa.temizIsim)
        item.itemMeta = meta
        return item
    }
}
