package me.bilolib.bobcase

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

object CsgoAnimasyon : Listener {
    private data class Session(val inv: Inventory, val items: List<KasaEsya>, val reward: ItemStack, val context: RewardContext, var task: BukkitTask? = null)
    private val sessions = mutableMapOf<UUID, Session>()
    fun active(player: Player) = sessions.containsKey(player.uniqueId)

    fun ac(player: Player, kasa: Kasa): Boolean {
        val items = kasa.esyaListesi.map { KasaEsya(it.item.cleanReward(), it.sans) }
        val reward = items.weightedReward() ?: return false
        val inv = BobGui.create(27, "${GenelAyarlar.renkler.random()}${LangManager.msg("opening_title")}")
        repeat(27) { inv.setItem(it, pane(Material.BLACK_STAINED_GLASS_PANE)) }
        inv.setItem(4, pane(Material.LIME_STAINED_GLASS_PANE))
        inv.setItem(22, pane(Material.LIME_STAINED_GLASS_PANE))
        for (i in 10..16) inv.setItem(i, items.weightedReward())
        val session = Session(inv, items, reward, RewardContext.from(kasa))
        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return false
        sessions[player.uniqueId] = session
        tick(player, session, 0)
        return true
    }
    private fun pane(material: Material) = ItemStack(material).apply {
        itemMeta = itemMeta?.apply { setDisplayName(" ") }
    }
    private fun tick(player: Player, s: Session, tick: Int) {
        if (sessions[player.uniqueId] !== s) return
        if (tick >= 50) {
            s.inv.setItem(13, s.reward.clone())
            flash(player, s, 0)
            return
        }
        for (i in 16 downTo 11) s.inv.setItem(i, s.inv.getItem(i - 1)?.clone())
        // At tick 46 the winning item enters the row and reaches slot 13 at tick 49.
        s.inv.setItem(10, if (tick == 46) s.reward.clone() else s.items.weightedReward())
        OptionsSettings.play(player, "tick")
        val delay = when { tick < 20 -> 2L; tick < 35 -> 3L; else -> 5L }
        s.task = Bukkit.getScheduler().runTaskLater(Bobcase.instance, Runnable { tick(player, s, tick + 1) }, delay)
    }
    private fun flash(player: Player, s: Session, index: Int) {
        if (sessions[player.uniqueId] !== s) return
        if (index >= 6) { player.closeInventory(); return }
        val colors = listOf(Material.LIME_STAINED_GLASS_PANE, Material.YELLOW_STAINED_GLASS_PANE, Material.ORANGE_STAINED_GLASS_PANE, Material.RED_STAINED_GLASS_PANE)
        s.inv.setItem(4, pane(colors[index % colors.size])); s.inv.setItem(22, pane(colors[index % colors.size]))
        OptionsSettings.play(player, "win", 1.5f)
        s.task = Bukkit.getScheduler().runTaskLater(Bobcase.instance, Runnable { flash(player, s, index + 1) }, 5L)
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        if (sessions[e.whoClicked.uniqueId]?.inv === e.view.topInventory) e.isCancelled = true
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        val s = sessions[player.uniqueId] ?: return
        if (s.inv !== e.inventory) return
        finish(player)
    }
    fun finish(player: Player) {
        val s = sessions.remove(player.uniqueId) ?: return
        s.task?.cancel()
        KasaAcmaListener.setSonAcilis(player, System.currentTimeMillis())
        player.deliverReward(s.context, s.reward)
    }
}
