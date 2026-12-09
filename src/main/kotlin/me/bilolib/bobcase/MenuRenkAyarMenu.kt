package me.bilolib.bobcase



import me.bilolib.bobcase.BobcaseMenu.ANA_MENU_BASLIK
import me.bilolib.bobcase.sqlite.MenuRenkDAO
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import java.util.*

object MenuRenkAyarMenu : Listener {

    private val renkKayitlari = mutableMapOf<UUID, List<Material>>()  // Her oyuncunun cam kayıtları
    private val aktifMenuler = mutableMapOf<UUID, String>() // Oyuncuya özel başlıklar


    val RENK_MENU_TITLE: String
        get() {
            val secilenChatRenk = GenelAyarlar.renkler.random()
            return "${secilenChatRenk}${LangManager.msg("color_settings_title")}"
        }
    fun ac(player: Player) {
        val plugin = Bobcase.instance
        val inv = BobGui.create(54, RENK_MENU_TITLE, "colors")

        // Kayıtlı camları ya da default beyaz camları koy
        val camlar = personalCamlar(player).ifEmpty { listOf(Material.WHITE_STAINED_GLASS_PANE) }
        for (i in 0 until 45) {
            val cam = if (i < camlar.size) ItemStack(camlar[i]) else null
            inv.setItem(i, cam)
        }

        // Alt satır siyah cam sabit
        val camRenkleri = MenuRenkAyarMenu.getCamlar(player)

// Önce 45–52 arasını özel olarak camla doldur (butonun olduğu 53 hariç)
        for (i in 45..52) {
            val cam = ItemStack(camRenkleri.random()).apply {
                itemMeta = itemMeta?.apply { setDisplayName(" ") }
            }
            inv.setItem(i, cam)
        }

        // Kaydet ve çık butonu 49. slotta
        val okItem = ItemStack(Material.ARROW).apply {
            itemMeta = itemMeta?.apply {
                val backTitle =  LangManager.msg("save_back_button")
                setDisplayName(ChatColor.translateAlternateColorCodes('&', backTitle))
            }
        }
        inv.setItem(53, okItem)

        inv.setItem(45, ItemStack(Material.PAPER).apply { itemMeta = itemMeta?.apply { setDisplayName(LangManager.msg("color_editor_select")) } })
        player.openInventory(inv)
    }
    @EventHandler
    fun onTiklama(event: InventoryClickEvent) {
        if (!BobGui.isKind(event.view.topInventory, "colors")) return
        val player = event.whoClicked as? Player ?: return
        event.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        val inv = event.view.topInventory
        if (event.rawSlot == 53) {
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (player.openInventory.topInventory === inv) PluginAyarMenu.ac(player) })
            return
        }
        if (!event.click.isLeftClick) return
        if (event.rawSlot in 0..44) inv.setItem(event.rawSlot, null)
        else if (event.clickedInventory === player.inventory) {
            val item = event.currentItem ?: return
            if (!item.type.name.endsWith("_STAINED_GLASS_PANE")) return
            val empty = (0..44).firstOrNull { inv.getItem(it) == null || inv.getItem(it)?.type?.isAir == true } ?: return
            inv.setItem(empty, ItemStack(item.type))
        }
    }
    @EventHandler
    fun onKapat(event: InventoryCloseEvent) {
        if (!BobGui.isKind(event.inventory, "colors")) return
        val player = event.player as? Player ?: return
        val camlar = (0..44).mapNotNull { event.inventory.getItem(it)?.type }.filter { it.name.endsWith("_STAINED_GLASS_PANE") }.distinct()
        val saved = camlar.ifEmpty { listOf(Material.WHITE_STAINED_GLASS_PANE) }
        if (!player.hasPermission("bobcase.admin")) return
        if (MenuRenkDAO.kaydet(player.uniqueId, saved)) renkKayitlari[player.uniqueId] = saved
    }

    fun getCamlar(player: Player): List<Material> {
        return OptionsSettings.theme().ifEmpty { personalCamlar(player) }
    }
    private fun personalCamlar(player: Player): List<Material> {
        return renkKayitlari[player.uniqueId] ?: listOf(
            Material.WHITE_STAINED_GLASS_PANE,
            Material.RED_STAINED_GLASS_PANE,
            Material.ORANGE_STAINED_GLASS_PANE,
            Material.YELLOW_STAINED_GLASS_PANE,
            Material.LIME_STAINED_GLASS_PANE,
            Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            Material.MAGENTA_STAINED_GLASS_PANE,
            Material.CYAN_STAINED_GLASS_PANE
        )
    }
    fun renkKayitYukle(uuid: UUID, camlar: List<Material>) {
        renkKayitlari[uuid] = camlar.ifEmpty { listOf(Material.WHITE_STAINED_GLASS_PANE) }
    }
}

