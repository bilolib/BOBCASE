package me.bilolib.bobcase


import me.bilolib.bobcase.menu.KazikazanMenu
import me.bilolib.bobcase.model.AnimasyonTuru
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Event
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.persistence.PersistentDataType
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import java.util.*

object KasaAcmaListener : Listener {

    private val sonAcilisZamani = mutableMapOf<UUID, Long>()
    private var delayMs = 5000L

    val DELAY_MS: Long get() = delayMs

    fun setDelay(ms: Long) {
        delayMs = ms.coerceAtLeast(0L)
    }

    fun setSonAcilis(player: Player, zaman: Long) {
        sonAcilisZamani[player.uniqueId] = zaman
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerInteract(event: PlayerInteractEvent) {
        val player = event.player
        if (event.action == Action.RIGHT_CLICK_BLOCK && event.useItemInHand() == Event.Result.DENY) return
        val item = event.item ?: return
        if (item.type == Material.AIR || !item.hasItemMeta()) return

        val meta = item.itemMeta ?: return
        val container = meta.persistentDataContainer
        val kasaKey = NamespacedKey(Bobcase.instance, "kasa")
        val kasaIsmi = container.get(kasaKey, PersistentDataType.STRING) ?: return
        val kasa = Bobcase.kasalar[kasaIsmi] ?: return

        when (event.action) {
            Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> {
                event.isCancelled = true

                if (CsgoAnimasyon.active(player) || RuletKasa.active(player) || KazikazanMenu.active(player)) return
                if (!OptionsSettings.allowed(player.world.name)) { player.sendMessage(LangManager.msg("options_world_denied")); return }
                if (!OptionsSettings.bool("security.creative") && player.gameMode == org.bukkit.GameMode.CREATIVE) { player.sendMessage(LangManager.msg("options_creative_denied")); return }
                if (!OptionsSettings.bool("security.offhand") && event.hand == EquipmentSlot.OFF_HAND) { player.sendMessage(LangManager.msg("options_offhand_denied")); return }
                // Permission kontrolü
                val perm = kasa.permission
                if (!perm.isNullOrBlank() && !player.hasPermission(perm)) {
                    val msg = LangManager.msg("no_permission_open_case")
                        .replace("{permission}", perm)
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', msg))

                    return
                }

                // Gecikme kontrolü
                val simdi = System.currentTimeMillis()
                sonAcilisZamani.entries.removeIf { simdi - it.value >= delayMs }
                val onceki = sonAcilisZamani[player.uniqueId] ?: 0L
                if (simdi - onceki < delayMs) {
                    val kalan = ((delayMs - (simdi - onceki)) / 1000.0).coerceAtLeast(0.1)
                    val saniye = "%.1f".format(kalan)
                    player.sendMessage(
                        ChatColor.translateAlternateColorCodes('&',
                            LangManager.msg("wait_to_open_case").replace("{seconds}", saniye)
                        )
                    )
                    return
                }

                if (kasa.esyaListesi.isEmpty()) {
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', LangManager.msg("case_empty")))
                    return
                }

                if (kasa.esyaListesi.none { ChanceMath.normalize(it.sans) > 0.0 }) {
                    player.sendMessage(LangManager.msg("case_no_positive_weight"))
                    return
                }

                val hand = event.hand ?: return
                val held = if (hand == EquipmentSlot.HAND) player.inventory.itemInMainHand else player.inventory.itemInOffHand
                if (held.itemMeta?.persistentDataContainer?.get(kasaKey, PersistentDataType.STRING) != kasaIsmi) return
                val ticket = try { OptionsData.reserve(player) } catch (e: Exception) {
                    Bobcase.instance.logger.warning("Opening reservation failed: ${e.message}")
                    player.sendMessage(LangManager.msg("options_error")); return
                }
                if (ticket == null) { player.sendMessage(LangManager.msg("options_limit_reached")); return }
                val consumed = held.clone().apply { amount = 1 }
                val remaining = if (held.amount > 1) held.clone().apply { amount -= 1 } else ItemStack(Material.AIR)
                if (hand == EquipmentSlot.HAND) player.inventory.setItemInMainHand(remaining)
                else player.inventory.setItemInOffHand(remaining)
                val opened = when (kasa.animasyonTuru) {
                    AnimasyonTuru.CSGO -> CsgoAnimasyon.ac(player, kasa)
                    AnimasyonTuru.RULET -> RuletKasa.ac(player, kasa, Bobcase.instance)
                    AnimasyonTuru.KAZIKAZAN -> KazikazanMenu.ac(player, kasa)
                }
                if (opened) sonAcilisZamani[player.uniqueId] = simdi
                else {
                    OptionsData.release(ticket)
                    val current = if (hand == EquipmentSlot.HAND) player.inventory.itemInMainHand else player.inventory.itemInOffHand
                    if (current.type.isAir || (current.isSimilar(consumed) && current.amount < current.maxStackSize)) {
                        val restored = consumed.clone().apply { amount = if (current.type.isAir) 1 else current.amount + 1 }
                        if (hand == EquipmentSlot.HAND) player.inventory.setItemInMainHand(restored)
                        else player.inventory.setItemInOffHand(restored)
                    } else player.giveOrDrop(consumed)
                    player.sendMessage(LangManager.msg("case_open_failed"))
                }
            }

            Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> {
                event.isCancelled = true
                if (CsgoAnimasyon.active(player) || RuletKasa.active(player) || KazikazanMenu.active(player)) return
                if (OptionsSettings.bool("advanced.preview") && OptionsSettings.allowed(player.world.name)) KasaOnizlemeMenu.ac(player, kasaIsmi)
            }

            else -> return
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        CsgoAnimasyon.finish(event.player)
        RuletKasa.finish(event.player)
        KazikazanMenu.finish(event.player)
    }
}
