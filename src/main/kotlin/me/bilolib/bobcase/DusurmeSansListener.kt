package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerChatEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object SansDusurmeListener : Listener {
    private data class Pending(val name: String, val target: String, val mob: Boolean, val crate: Kasa)
    private val pending = ConcurrentHashMap<UUID, Pending>()
    fun beklemeyeAl(player: Player, kasaIsmi: String, hedef: String, mob: Boolean) {
        Bobcase.instance.cancelAdminPrompts(player)
        val crate = Bobcase.kasalar[kasaIsmi] ?: return
        pending[player.uniqueId] = Pending(kasaIsmi, hedef, mob, crate)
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
                pending.remove(player.uniqueId); player.sendMessage(LangManager.msg("operation_cancelled")); return@Runnable
            }
            val value = ChanceMath.parsePercent(text)
            if (value == null) { player.sendMessage(LangManager.msg("invalid_number")); return@Runnable }
            val kasa = Bobcase.kasalar[request.name]
            if (kasa == null || kasa !== request.crate) { pending.remove(player.uniqueId); player.sendMessage(LangManager.msg("drop_crate_not_found")); return@Runnable }
            when {
                request.mob && request.target in kasa.dusurmeMobList -> kasa.dusurmeMobSanslari[request.target] = value
                !request.mob && request.target in kasa.dusurmeBlockList -> kasa.dusurmeBlockSanslari[request.target] = value
                else -> { pending.remove(player.uniqueId); player.sendMessage(LangManager.msg("must_save_before_chance")); return@Runnable }
            }
            KasaDAO.kasaKaydet(kasa)
            pending.remove(player.uniqueId)
            player.sendMessage(LangManager.msg("drop_chance_set").replace("%target%", request.target).replace("%chance%", text).replace("{target}", request.target).replace("{value}", text))
            DusurmeAyarMenu.ac(player, request.name)
        })
    }
    @EventHandler fun onQuit(e: PlayerQuitEvent) { pending.remove(e.player.uniqueId) }
    fun cancelPending(player: Player) { pending.remove(player.uniqueId) }
}
