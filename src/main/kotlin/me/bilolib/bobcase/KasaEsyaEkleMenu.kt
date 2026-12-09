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
import org.bukkit.ChatColor
import java.util.UUID
import java.util.Locale

object KasaEsyaEkleMenu : Listener {
    private data class Session(val inv: Inventory, val name: String, val crate: Kasa, var snapshot: List<Pair<KasaEsya, Double>>)
    private val sessions = mutableMapOf<UUID, Session>()
    fun ac(player: Player, kasaIsmi: String) {
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[kasaIsmi] ?: return
        val inv = BobGui.create(54, "${GenelAyarlar.renkler.random()}${LangManager.msg("items_menu_title")}")
        for (i in 45..52) inv.setItem(i, ItemStack(MenuRenkAyarMenu.getCamlar(player).random()).apply { itemMeta = itemMeta?.apply { setDisplayName(" ") } })
        inv.setItem(45, ItemStack(Material.PAPER).apply { itemMeta = itemMeta?.apply {
            setDisplayName(LangManager.msg("info_title"))
            lore = listOf(LangManager.msg("reward_editor_add"), LangManager.msg("reward_editor_remove"), LangManager.msg("reward_editor_chance"))
        } })
        inv.setItem(53, ItemStack(Material.ARROW).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("back_button")) } })
        refresh(inv, kasa)
        player.openInventory(inv)
        if (player.openInventory.topInventory === inv) sessions[player.uniqueId] = Session(inv, kasaIsmi, kasa, snapshot(kasa))
    }
    private fun snapshot(kasa: Kasa) = kasa.esyaListesi.map { it to it.sans }
    private fun refresh(inv: Inventory, kasa: Kasa) {
        val total = kasa.esyaListesi.sumOf { ChanceMath.normalize(it.sans) }
        for (i in 0..44) {
            val reward = kasa.esyaListesi.getOrNull(i)
            inv.setItem(i, reward?.let {
                it.item.cleanReward().apply {
                    itemMeta = itemMeta?.apply {
                        val lines = lore.orEmpty().toMutableList()
                        val weight = ChanceMath.normalize(it.sans)
                        lines.add(LangManager.msg("chance_line").replace("%chance%", String.format(Locale.ROOT, "%.4f", weight * 100)))
                        lines.add(LangManager.msg("effective_chance").replace("%chance%", String.format(Locale.ROOT, "%.4f", if (total > 0) weight * 100 / total else 0.0)))
                        lore = lines
                    }
                }
            })
        }
    }
    @EventHandler fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        val s = sessions[player.uniqueId] ?: return
        if (s.inv !== e.view.topInventory) return
        e.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[s.name] ?: return
        if (kasa !== s.crate || s.snapshot.size != kasa.esyaListesi.size || s.snapshot.indices.any {
                s.snapshot[it].first !== kasa.esyaListesi[it] || s.snapshot[it].second != kasa.esyaListesi[it].sans
            }) {
            player.sendMessage(LangManager.msg("editor_stale"))
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (sessions[player.uniqueId] === s) ac(player, s.name) })
            return
        }
        if (e.rawSlot == 53) {
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
                if (sessions[player.uniqueId] === s) KasaAyarMenu.ac(player, s.name)
            }); return
        }
        if (e.rawSlot in 0..44) {
            if (e.rawSlot !in kasa.esyaListesi.indices) return
            when (e.click) {
                ClickType.LEFT -> { kasa.esyaListesi.removeAt(e.rawSlot); KasaDAO.kasaKaydet(kasa); s.snapshot = snapshot(kasa); refresh(s.inv, kasa) }
                ClickType.RIGHT -> {
                    SansAyarListener.beklemeyeAl(player, s.name, e.rawSlot)
                    player.sendMessage(LangManager.msg("chance_input_instruction"))
                    Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (sessions[player.uniqueId] === s) player.closeInventory() })
                }
                else -> return
            }
        } else if (e.clickedInventory === player.inventory && (e.click == ClickType.LEFT || e.click == ClickType.SHIFT_LEFT)) {
            val item = e.currentItem ?: return
            if (item.type.isAir || kasa.esyaListesi.size >= 45) return
            kasa.esyaListesi.add(KasaEsya(item.cleanReward(), 1.0))
            KasaDAO.kasaKaydet(kasa); s.snapshot = snapshot(kasa); refresh(s.inv, kasa)
        }
    }
    @EventHandler fun onClose(e: InventoryCloseEvent) {
        if (sessions[e.player.uniqueId]?.inv === e.inventory) sessions.remove(e.player.uniqueId)
    }
}
