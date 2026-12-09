package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import java.util.UUID

object KasalarListMenu : Listener {
    private data class Session(val inv: Inventory, val crates: List<Kasa>, val page: Int)
    private val sessions = mutableMapOf<UUID, Session>()
    fun ac(player: Player, requestedPage: Int = 0) {
        if (!player.hasPermission("bobcase.admin")) return
        val crates = Bobcase.kasalar.values.toList()
        val last = ((crates.size - 1).coerceAtLeast(0)) / 45
        val page = requestedPage.coerceIn(0, last)
        val items = crates.drop(page * 45).take(45)
        val inv = BobGui.create(54, "${GenelAyarlar.renkler.random()}${LangManager.msg("menu_crates_title")} (${page + 1}/${last + 1})")
        items.forEachIndexed { index, kasa -> inv.setItem(index, kasa.gorunumItem.clone().apply {
            amount = 1
            itemMeta = itemMeta?.apply { setDisplayName(kasa.renkliIsim); lore = listOf(LangManager.msg("case_take"), LangManager.msg("case_settings")) }
        }) }
        fun button(slot: Int, material: Material, key: String) { inv.setItem(slot, ItemStack(material).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg(key)) } }) }
        if (page > 0) button(45, Material.ARROW, "previous_page")
        button(49, Material.BOOK, "back_button")
        if (page < last) button(53, Material.ARROW, "next_page")
        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return
        sessions[player.uniqueId] = Session(inv, items, page)
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        val s = sessions[player.uniqueId] ?: return
        if (s.inv !== e.view.topInventory) return
        e.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        fun navigate(action: () -> Unit) { Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (sessions[player.uniqueId] === s) action() }) }
        when (e.rawSlot) {
            45 -> { if (s.page > 0) navigate { ac(player, s.page - 1) }; return }
            49 -> { navigate { BobcaseMenu.openMenu(player) }; return }
            53 -> { if (s.inv.getItem(53) != null) navigate { ac(player, s.page + 1) }; return }
        }
        val displayed = s.crates.getOrNull(e.rawSlot) ?: return
        val name = displayed.temizIsim
        val kasa = Bobcase.kasalar[name]?.takeIf { it === displayed } ?: return
        when (e.click) {
            ClickType.LEFT -> navigate { KasaAyarMenu.ac(player, name) }
            ClickType.RIGHT -> BobCaseEvent.caseItem(kasa)?.let { player.giveOrDrop(it) }
            else -> return
        }
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) { if (sessions[e.player.uniqueId]?.inv === e.inventory) sessions.remove(e.player.uniqueId) }
}
