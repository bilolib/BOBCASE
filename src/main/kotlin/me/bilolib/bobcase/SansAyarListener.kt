package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerChatEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object SansAyarListener : Listener {
    private data class Pending(val name: String, val reward: KasaEsya)
    private val pending = ConcurrentHashMap<UUID, Pending>()
    fun beklemeyeAl(player: Player, kasaIsmi: String, index: Int) {
        Bobcase.instance.cancelAdminPrompts(player)
        val reward = Bobcase.kasalar[kasaIsmi]?.esyaListesi?.getOrNull(index) ?: return
        pending[player.uniqueId] = Pending(kasaIsmi, reward)
    }
    @EventHandler fun onChat(e: AsyncPlayerChatEvent) {
        val player = e.player
        val request = pending[player.uniqueId] ?: return
        val text = e.message.trim()
        e.isCancelled = true
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
            if (pending[player.uniqueId] !== request || !player.isOnline) return@Runnable
            if (!player.hasPermission("bobcase.admin")) { pending.remove(player.uniqueId); return@Runnable }
            if (text.equals(LangManager.msg("cancel_keyword"), true)) {
                pending.remove(player.uniqueId)
                player.sendMessage(LangManager.msg("chance_setting_cancelled")); return@Runnable
            }
            val value = ChanceMath.parsePercent(text)
            if (value == null) { player.sendMessage(LangManager.msg("invalid_number")); return@Runnable }
            val kasa = Bobcase.kasalar[request.name]
            if (kasa == null || kasa.esyaListesi.none { it === request.reward }) {
                pending.remove(player.uniqueId)
                player.sendMessage(LangManager.msg("case_or_item_not_found")); return@Runnable
            }
            request.reward.sans = value
            KasaDAO.kasaKaydet(kasa)
            pending.remove(player.uniqueId)
            player.sendMessage(LangManager.msg("chance_value_set").replace("%value%", text))
            KasaEsyaEkleMenu.ac(player, request.name)
        })
    }
    @EventHandler fun onQuit(e: PlayerQuitEvent) { pending.remove(e.player.uniqueId) }
    fun cancelPending(player: Player) { pending.remove(player.uniqueId) }
}
