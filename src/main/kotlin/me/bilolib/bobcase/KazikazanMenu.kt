package me.bilolib.bobcase.menu

import me.bilolib.bobcase.*
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

object KazikazanMenu : Listener {
    private data class Session(val inv: Inventory, val rewards: List<ItemStack>, val context: RewardContext, val revealed: MutableSet<Int> = linkedSetOf(), var winner: ItemStack? = null, var task: BukkitTask? = null)
    private val sessions = mutableMapOf<UUID, Session>()
    fun active(player: Player) = sessions.containsKey(player.uniqueId)
    fun ac(player: Player, kasa: Kasa): Boolean {
        val rewards = (0 until 27).map { kasa.esyaListesi.weightedReward() ?: return false }
        val inv = BobGui.create(27, "${GenelAyarlar.renkler.random()}${LangManager.msg("scratch_case_title")}")
        repeat(27) { slot -> inv.setItem(slot, ItemStack(Material.BLACK_STAINED_GLASS_PANE).apply {
            itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("scratch_to_win")) }
        }) }
        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return false
        sessions[player.uniqueId] = Session(inv, rewards, RewardContext.from(kasa))
        return true
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        val s = sessions[player.uniqueId] ?: return
        if (s.inv !== e.view.topInventory) return
        e.isCancelled = true
        if (s.winner != null || s.revealed.size >= 3 || e.rawSlot !in 0..26 || !e.click.isLeftClick && !e.click.isRightClick) return
        if (!s.revealed.add(e.rawSlot)) return
        val reward = s.rewards[e.rawSlot]
        s.inv.setItem(e.rawSlot, reward.clone())
        OptionsSettings.play(player, "scratch")
        if (s.revealed.count { s.rewards[it] == reward } >= 2) {
            s.winner = reward.clone()
            OptionsSettings.play(player, "win", 1.5f)
        }
        if (s.winner != null || s.revealed.size >= 3) {
            s.task = Bukkit.getScheduler().runTaskLater(Bobcase.instance, Runnable {
                if (sessions[player.uniqueId] === s && player.openInventory.topInventory === s.inv) player.closeInventory()
            }, 30L)
        }
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        if (sessions[player.uniqueId]?.inv !== e.inventory) return
        finish(player)
    }
    fun finish(player: Player) {
        val s = sessions.remove(player.uniqueId) ?: return
        s.task?.cancel()
        KasaAcmaListener.setSonAcilis(player, System.currentTimeMillis())
        s.winner?.let { player.deliverReward(s.context, it) }
    }
}
