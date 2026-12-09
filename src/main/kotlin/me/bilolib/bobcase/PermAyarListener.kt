package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerChatEvent

object PermAyarListener : Listener {

    // Player → kasaIsmi, izin ayarlamak için beklemede olan oyuncular
    private data class Pending(val crate: Kasa)
    private val izinBekleyen = java.util.concurrent.ConcurrentHashMap<Player, Pending>()

    // Bu fonksiyonla başka yerden beklemeye alabiliriz
    fun izinBeklemeyeAl(player: Player, kasaIsmi: String) {
        Bobcase.instance.cancelAdminPrompts(player)
        val crate = Bobcase.kasalar[kasaIsmi] ?: return
        izinBekleyen[player] = Pending(crate)
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', LangManager.msg("enter_permission_message")))

    }

    @EventHandler
    fun onPlayerChat(event: AsyncPlayerChatEvent) {
        val player = event.player
        val request = izinBekleyen[player] ?: return
        val kasaIsmi = request.crate.temizIsim

        event.isCancelled = true
        val mesaj = event.message.trim()
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
            if (!player.isOnline || !player.hasPermission("bobcase.admin") || izinBekleyen[player] !== request) return@Runnable

        if (mesaj.equals(LangManager.msg("cancel_keyword"), ignoreCase = true)){
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', LangManager.msg("permission_setup_cancelled")))

            izinBekleyen.remove(player)
            return@Runnable
        }

        // İzin adı olarak kabul et
        val kasa = Bobcase.kasalar[kasaIsmi]
        if (kasa === request.crate) {
            kasa.permission = mesaj
            KasaDAO.kasaKaydet(kasa)
            player.sendMessage(
                ChatColor.translateAlternateColorCodes('&', LangManager.msg("case_permission_set").replace("{permission}", mesaj))
            )

        } else {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', LangManager.msg("case_not_found")))

        }

        izinBekleyen.remove(player)

        // Menü tekrar açılabilir, main thread’de çalıştır
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
            KasaAyarMenu.ac(player, kasaIsmi)
        })
        })
    }

    @EventHandler fun onQuit(e: org.bukkit.event.player.PlayerQuitEvent) { izinBekleyen.remove(e.player) }
    fun cancelPending(player: Player) { izinBekleyen.remove(player) }
}
