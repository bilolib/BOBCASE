package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

object KasaItemMenu : Listener {
    private data class Session(val inv: Inventory, val name: String, val crate: Kasa)
    private val sessions = mutableMapOf<Player, Session>()
    fun ac(player: Player, kasaIsmi: String) {
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[kasaIsmi] ?: return
        val inv = BobGui.create(9, "${GenelAyarlar.renkler.random()}${LangManager.msg("case_appearance_title")}")
        for (i in 0..8) inv.setItem(i, ItemStack(MenuRenkAyarMenu.getCamlar(player).random()).apply { itemMeta = itemMeta?.apply { setDisplayName(" ") } })
        inv.setItem(3, kasa.gorunumItem.clone())
        inv.setItem(5, ItemStack(Material.ARROW).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("back_button")) } })
        inv.setItem(0, ItemStack(Material.PAPER).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("appearance_editor_select")) } })
        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return
        sessions[player] = Session(inv, kasaIsmi, kasa)
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        val s = sessions[player] ?: return
        if (s.inv !== e.view.topInventory) return
        e.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        if (e.rawSlot == 5) {
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (sessions[player] === s) KasaAyarMenu.ac(player, s.name) }); return
        }
        if (e.clickedInventory !== player.inventory || !e.click.isLeftClick) return
        val item = e.currentItem ?: return
        if (item.type.isAir) return
        val kasa = Bobcase.kasalar[s.name]?.takeIf { it === s.crate } ?: return
        kasa.gorunumItem = item.clone().apply { amount = 1 }
        KasaDAO.kasaKaydet(kasa)
        s.inv.setItem(3, kasa.gorunumItem.clone())
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        if (sessions[player]?.inv === e.inventory) sessions.remove(player)
    }
}
