package me.bilolib.bobcase

import me.bilolib.bobcase.menu.KasaAnimasyonAyarMenu
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

object KasaAyarMenu : Listener {
    private data class Session(val inv: Inventory, val name: String, val crate: Kasa)
    private val sessions = mutableMapOf<Player, Session>()
    fun ac(player: Player, kasaIsmi: String?) {
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = kasaIsmi?.let { Bobcase.kasalar[it] } ?: run { player.sendMessage(LangManager.msg("invalid_crate_name")); return }
        val inv = BobGui.create(27, "${GenelAyarlar.renkler.random()}${LangManager.msg("crate_settings_title")}")
        for (i in 0..26) inv.setItem(i, ItemStack(MenuRenkAyarMenu.getCamlar(player).random()).apply { itemMeta = itemMeta?.apply { setDisplayName(" ") } })
        fun button(slot: Int, material: Material, key: String) { inv.setItem(slot, ItemStack(material).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg(key)) } }) }
        button(4, Material.KNOWLEDGE_BOOK, "permission_setting_title")
        inv.getItem(4)?.let { item -> item.itemMeta = item.itemMeta?.apply { lore = listOf(LangManager.msg("permission_given"), kasa.permission ?: LangManager.msg("no_permission_assigned")) }; inv.setItem(4, item) }
        button(10, Material.CHEST, "crate_add_item")
        button(12, Material.DISPENSER, "crate_drop_setting")
        button(8, Material.REDSTONE, "crate_delete")
        button(26, Material.BOOK, "back_button")
        button(22, Material.ENDER_EYE, "crate_open_styles")
        inv.setItem(14, kasa.gorunumItem.clone().apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("change_crate_appearance")) } })
        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return
        sessions[player] = Session(inv, kasa.temizIsim, kasa)
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        val s = sessions[player] ?: return
        if (s.inv !== e.view.topInventory) return
        e.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[s.name]?.takeIf { it === s.crate } ?: return
        val slot = e.rawSlot
        val left = e.click.isLeftClick
        val right = e.click.isRightClick
        if (!left && !right) return
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
            if (!player.hasPermission("bobcase.admin") || sessions[player] !== s || Bobcase.kasalar[s.name] !== kasa) return@Runnable
            when (slot) {
                4 -> if (left) { player.closeInventory(); PermAyarListener.izinBeklemeyeAl(player, s.name) } else if (right) { kasa.permission = null; KasaDAO.kasaKaydet(kasa); player.sendMessage(LangManager.msg("permission_removed")); ac(player, s.name) }
                10 -> KasaEsyaEkleMenu.ac(player, s.name)
                12 -> DusurmeAyarMenu.ac(player, s.name)
                14 -> KasaItemMenu.ac(player, s.name)
                22 -> KasaAnimasyonAyarMenu.oyuncuyaAnimasyonSecimMenusuAc(player, s.name)
                26 -> BobcaseMenu.openMenu(player)
                8 -> { KasaDAO.kasaSil(s.name); Bobcase.kasalar.remove(s.name); player.sendMessage(LangManager.msg("crate_deleted").replace("{name}", s.name)); KasalarListMenu.ac(player) }
            }
        })
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        if (sessions[player]?.inv === e.inventory) sessions.remove(player)
    }
}
