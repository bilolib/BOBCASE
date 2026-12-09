package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.ItemStack

object DusurmeAyarMenu : Listener {

    private data class Session(val inventory: org.bukkit.inventory.Inventory, val name: String, val crate: Kasa, val targets: List<Pair<Boolean, String>>)
    private val aktifMenuler = mutableMapOf<Player, Session>()

    private fun ItemStack.addOrUpdateSansLore(sans: Double): ItemStack {
        val meta = itemMeta ?: return this
        val lore = meta.lore?.toMutableList() ?: mutableListOf()

        val chanceText = LangManager.msg("chance_prefix").replace("{value}", "${String.format(java.util.Locale.ROOT, "%.4f", sans * 100)}")
        lore.add(ChatColor.translateAlternateColorCodes('&', chanceText))

        meta.lore = lore
        itemMeta = meta
        return this
    }

    private fun mobNameToMaterial(mobName: String): Material? {
        return when (mobName) {
            "ENDER_DRAGON" -> Material.DRAGON_EGG
            "WITHER" -> Material.WITHER_SKELETON_SKULL
            else -> Material.getMaterial("${mobName}_SPAWN_EGG")
        }
    }

    private fun materialToMobName(material: Material): String? {
        return when (material) {
            Material.DRAGON_EGG -> "ENDER_DRAGON"
            Material.WITHER_SKELETON_SKULL -> "WITHER"
            else -> {
                val name = material.name
                if (name.endsWith("_SPAWN_EGG")) name.removeSuffix("_SPAWN_EGG")
                else null
            }
        }
    }


    val secilenChatRenk = GenelAyarlar.renkler.random()

    val DROP_BASLIK: String
        get() {
            val secilenChatRenk = GenelAyarlar.renkler.random()
            return "${secilenChatRenk}${LangManager.msg("drop_menu_title")}"
        }
    fun ac(player: Player, kasaIsmi: String) {
        if (!player.hasPermission("bobcase.admin")) return
        val inv = BobGui.create(54, DROP_BASLIK)

        val camRenkleri = MenuRenkAyarMenu.getCamlar(player)

// Önce 45–52 arasını özel olarak camla doldur (butonun olduğu 53 hariç)
        for (i in 45..52) {
            val cam = ItemStack(camRenkleri.random()).apply {
                itemMeta = itemMeta?.apply { setDisplayName(" ") }
            }
            inv.setItem(i, cam)
        }

        val bilgi = ItemStack(Material.PAPER).apply {
            val meta = itemMeta
            meta?.setDisplayName(ChatColor.translateAlternateColorCodes('&', LangManager.msg("info_title")))
            meta?.lore = listOf(
                ChatColor.translateAlternateColorCodes('&', LangManager.msg("drop_editor_add")),
                ChatColor.translateAlternateColorCodes('&', LangManager.msg("drop_editor_remove"))
            )
            itemMeta = meta
        }
        inv.setItem(45, bilgi)

        val geriButon = ItemStack(Material.ARROW).apply {
            itemMeta = itemMeta?.apply {
                setDisplayName(ChatColor.translateAlternateColorCodes('&', LangManager.msg("save_back_button")))
            }
        }
        inv.setItem(53, geriButon)

        val kasa = Bobcase.kasalar[kasaIsmi] ?: return

        val itemler = mutableListOf<ItemStack>()
        val targets = mutableListOf<Pair<Boolean, String>>()

        // Moblar için itemler ve şans lore ekleme
        kasa.dusurmeMobList.forEach { mobName ->
            mobNameToMaterial(mobName)?.let { mat ->
                val item = ItemStack(mat)
                val sans = kasa.dusurmeMobSanslari[mobName] ?: 1.0
                item.addOrUpdateSansLore(sans)
                itemler.add(item)
                targets.add(true to mobName)
            }
        }

        // Bloklar için itemler ve şans lore ekleme
        kasa.dusurmeBlockList.forEach { blockName ->
            Material.getMaterial(blockName)?.let { mat ->
                val item = ItemStack(mat)
                val sans = kasa.dusurmeBlockSanslari[blockName] ?: 1.0
                item.addOrUpdateSansLore(sans)
                itemler.add(item)
                targets.add(false to blockName)
            }
        }

        itemler.take(45).forEachIndexed { index, item -> inv.setItem(index, item) }

        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return
        aktifMenuler[player] = Session(inv, kasaIsmi, kasa, targets.take(45))
    }

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val session = aktifMenuler[player] ?: return
        if (session.inventory !== event.view.topInventory) return
        event.isCancelled = true
        if (!player.hasPermission("bobcase.admin")) return
        val kasa = Bobcase.kasalar[session.name]?.takeIf { it === session.crate } ?: return
        val slot = event.rawSlot
        if (slot == 53) {
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (aktifMenuler[player] === session) KasaAyarMenu.ac(player, session.name) })
            return
        }
        val item = event.currentItem ?: return
        val selected = if (slot in 0..44) session.targets.getOrNull(slot) ?: return else null
        val mob = if (selected != null) selected.second.takeIf { selected.first } else materialToMobName(item.type)
        val block = if (selected != null) selected.second.takeIf { !selected.first } else item.type.name.takeIf { mob == null && item.type.isBlock && !item.type.isAir }
        val target = mob ?: block ?: return
        if (selected != null && (if (selected.first) target !in kasa.dusurmeMobList else target !in kasa.dusurmeBlockList)) {
            Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (aktifMenuler[player] === session) ac(player, session.name) })
            return
        }
        if (slot in 0..44) {
            if (event.click == org.bukkit.event.inventory.ClickType.RIGHT) {
                SansDusurmeListener.beklemeyeAl(player, session.name, target, mob != null)
                player.sendMessage(LangManager.msg("drop_chance_prompt").replace("{target}", target))
                Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (aktifMenuler[player] === session) player.closeInventory() })
                return
            }
            if (event.click != org.bukkit.event.inventory.ClickType.LEFT) return
            if (mob != null) { kasa.dusurmeMobList.remove(mob); kasa.dusurmeMobSanslari.remove(mob) }
            else { kasa.dusurmeBlockList.remove(target); kasa.dusurmeBlockSanslari.remove(target) }
        } else if (event.clickedInventory === player.inventory && (event.click == org.bukkit.event.inventory.ClickType.LEFT || event.click == org.bukkit.event.inventory.ClickType.SHIFT_LEFT)) {
            if (kasa.dusurmeMobList.size + kasa.dusurmeBlockList.size >= 45) return
            if (mob != null) { if (mob !in kasa.dusurmeMobList) kasa.dusurmeMobList.add(mob); kasa.dusurmeMobSanslari.putIfAbsent(mob, 1.0) }
            else { if (target !in kasa.dusurmeBlockList) kasa.dusurmeBlockList.add(target); kasa.dusurmeBlockSanslari.putIfAbsent(target, 1.0) }
        } else return
        KasaDAO.kasaKaydet(kasa)
        Bukkit.getScheduler().runTask(Bobcase.instance, Runnable { if (aktifMenuler[player] === session) ac(player, session.name) })
    }
    @EventHandler fun onInventoryClose(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return
        if (aktifMenuler[player]?.inventory === event.inventory) aktifMenuler.remove(player)
    }
}
