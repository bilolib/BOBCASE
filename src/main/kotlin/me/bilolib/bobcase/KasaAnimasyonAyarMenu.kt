package me.bilolib.bobcase.menu

import me.bilolib.bobcase.BobGui

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import me.bilolib.bobcase.model.AnimasyonTuru
import me.bilolib.bobcase.Bobcase
import me.bilolib.bobcase.GenelAyarlar
import me.bilolib.bobcase.Kasa
import me.bilolib.bobcase.KasaAyarMenu
import me.bilolib.bobcase.KasaDAO
import me.bilolib.bobcase.LangManager
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent

object KasaAnimasyonAyarMenu : Listener {

    private data class Session(val inv: org.bukkit.inventory.Inventory, val name: String, val crate: Kasa)
    private val aktifMenuler = mutableMapOf<Player, Session>()


    val stylemanu: String
        get() {
            val secilenChatRenk = GenelAyarlar.renkler.random()
            return "${secilenChatRenk}${LangManager.msg("style_select_title")}"
        }

    fun oyuncuyaAnimasyonSecimMenusuAc(player: Player, kasaIsmi: String) {
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[kasaIsmi] ?: return
        val menu = BobGui.create(9, stylemanu)


        val cam = ItemStack(Material.BLACK_STAINED_GLASS_PANE).apply {
            itemMeta = itemMeta?.apply { setDisplayName(" ") }
        }
        repeat(9) { i -> menu.setItem(i, cam) }

        fun animasyonItem(tur: AnimasyonTuru, isim: String): ItemStack {
            val mat = if (kasa.animasyonTuru == tur) Material.LIME_DYE else Material.GRAY_DYE
            return ItemStack(mat).apply {
                itemMeta = itemMeta?.apply {
                    setDisplayName("§b$isim")
                    val lore = mutableListOf(
                        ChatColor.translateAlternateColorCodes('&', LangManager.msg("select_this_style"))
                    )
                    if (kasa.animasyonTuru == tur) {
                        lore.add(ChatColor.translateAlternateColorCodes('&', LangManager.msg("selected")))
                    }
                    this.lore = lore
                }
            }
        }

        menu.setItem(0, animasyonItem(AnimasyonTuru.CSGO, LangManager.msg("animation_type.csgo")))
        menu.setItem(1, animasyonItem(AnimasyonTuru.RULET, LangManager.msg("animation_type.spin")))
        menu.setItem(2, animasyonItem(AnimasyonTuru.KAZIKAZAN, LangManager.msg("animation_type.Scratch")))

        val geri = ItemStack(Material.ARROW).apply {
            itemMeta = itemMeta?.apply {
                setDisplayName(ChatColor.translateAlternateColorCodes('&', LangManager.msg("back_button")))
            }
        }
        menu.setItem(8, geri)

        player.openInventory(menu)
        if (player.openInventory.topInventory !== menu) return
        aktifMenuler[player] = Session(menu, kasaIsmi, kasa)
    }

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val session = aktifMenuler[player] ?: return
        if (session.inv !== event.view.topInventory) return
        event.isCancelled = true
        if (!player.hasPermission("bobcase.admin") || !event.click.isLeftClick) return
        val kasa = Bobcase.kasalar[session.name]?.takeIf { it === session.crate } ?: return
        val slot = event.rawSlot
        if (slot !in listOf(0, 1, 2, 8)) return
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable {
            if (!player.hasPermission("bobcase.admin") || aktifMenuler[player] !== session || Bobcase.kasalar[session.name] !== kasa) return@Runnable
            if (slot == 8) { KasaAyarMenu.ac(player, session.name); return@Runnable }
            kasa.animasyonTuru = when (slot) { 0 -> AnimasyonTuru.CSGO; 1 -> AnimasyonTuru.RULET; else -> AnimasyonTuru.KAZIKAZAN }
            KasaDAO.kasaKaydet(kasa)
            oyuncuyaAnimasyonSecimMenusuAc(player, session.name)
        })
    }
    @EventHandler fun onClose(e: org.bukkit.event.inventory.InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        if (aktifMenuler[player]?.inv === e.inventory) aktifMenuler.remove(player)
    }
}
