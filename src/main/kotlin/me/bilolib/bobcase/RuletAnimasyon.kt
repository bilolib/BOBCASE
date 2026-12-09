package me.bilolib.bobcase

import me.bilolib.bobcase.Bobcase
import me.bilolib.bobcase.GenelAyarlar
import me.bilolib.bobcase.Kasa
import me.bilolib.bobcase.KasaAcmaListener
import me.bilolib.bobcase.LangManager
import org.bukkit.*
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import java.util.*
import kotlin.collections.set

object RuletKasa : Listener {

    private val ruletSlotlari = listOf(11, 12, 13, 14, 15, 24, 33, 42, 41, 40, 39, 38, 29, 20)
    private val aktifMenuler = mutableMapOf<Player, Inventory>()
    private val contexts = mutableMapOf<Player, RewardContext>()
    private val rewards = mutableMapOf<Player, ItemStack>()
    fun active(player: Player) = aktifMenuler.containsKey(player)
    private val spinTasks = mutableMapOf<Player, BukkitTask>()
    private val slotIndex = mutableMapOf<Player, Int>()
    private val sesTekrarlamaGorev = mutableMapOf<Player, BukkitTask>()
    private val renkDegistirmeGorev = mutableMapOf<Player, BukkitTask>()


    val ruletcase: String
        get() {
            val secilenChatRenk = GenelAyarlar.renkler.random()
            return "${secilenChatRenk}${LangManager.msg("opening_title")}"
        }

    fun ac(player: Player, kasa: Kasa, plugin: JavaPlugin): Boolean {
        val inv = BobGui.create(54, ruletcase)

        val esyalar = kasa.esyaListesi
        val reward = esyalar.weightedReward() ?: return false


        val siyahCam = ItemStack(Material.BLACK_STAINED_GLASS_PANE).apply {
            itemMeta = itemMeta?.apply { setDisplayName(" ") }
        }
        for (i in 0 until 54) inv.setItem(i, siyahCam)

        val maxTick = 40 + Random().nextInt(20)
        val esyaListesi = mutableListOf<ItemStack>()
        repeat(ruletSlotlari.size) {
            val item = esyalar.weightedReward() ?: reward.clone()
            esyaListesi.add(item)
        }
        esyaListesi[(maxTick - 1) % ruletSlotlari.size] = reward.clone()

        ruletSlotlari.forEachIndexed { i, slot ->
            inv.setItem(slot, esyaListesi[i])
        }

        player.openInventory(inv)
        if (player.openInventory.topInventory !== inv) return false
        aktifMenuler[player] = inv
        rewards[player] = reward
        contexts[player] = RewardContext.from(kasa)
        slotIndex[player] = 0

        spinTasks[player] = object : BukkitRunnable() {
            var tick = 0
            var delayCounter = 0L
            var delay = 1L
            val yavaslamaBaslangicTick = maxTick * (0.4 + Math.random() * 0.3)

            override fun run() {
                if (!player.isOnline || aktifMenuler[player] !== inv) {
                    cancel()
                    return
                }

                delayCounter++
                if (delayCounter < delay) return
                delayCounter = 0

                val index = slotIndex[player] ?: 0
                val currentSlot = ruletSlotlari[index % ruletSlotlari.size]

                // Restore the previous highlight by index, even if the reward is glass.
                if (tick > 0) {
                    val previous = (index + ruletSlotlari.size - 1) % ruletSlotlari.size
                    inv.setItem(ruletSlotlari[previous], esyaListesi[previous].clone())
                }
                val renk = Material.LIME_STAINED_GLASS_PANE

                val camItem = ItemStack(renk).apply {
                    val donuyorText = ChatColor.translateAlternateColorCodes('&', LangManager.msg("spinning_glass_display"))
                    itemMeta = itemMeta?.apply { setDisplayName(donuyorText) }

                }
                inv.setItem(currentSlot, camItem)

                OptionsSettings.play(player, "tick")

                slotIndex[player] = (index + 1) % ruletSlotlari.size
                tick++

                if (tick > yavaslamaBaslangicTick && delay < 6L) {
                    if (Math.random() < 0.6) delay++
                }

                if (tick >= maxTick) {
                    cancel()

                    val kazananIndex = (slotIndex[player]?.minus(1) ?: ruletSlotlari.size - 1).let {
                        if (it < 0) ruletSlotlari.size - 1 else it
                    }
                    val kazananSlot = ruletSlotlari[kazananIndex]

                    inv.setItem(kazananSlot, reward.clone())

                    player.updateInventory()

                    sesTekrarlamaGorev[player]?.cancel()
                    val sesTask = object : BukkitRunnable() {
                        override fun run() {
                            if (!player.isOnline || aktifMenuler[player] !== inv) {
                                cancel()
                                return
                            }
                            OptionsSettings.play(player, "win", 1.5f)
                        }
                    }.runTaskTimer(plugin, 0L, 5L)
                    sesTekrarlamaGorev[player] = sesTask

                    renkDegistirmeGorev[player]?.cancel()
                    val renkTask = object : BukkitRunnable() {
                        val camRenkleri = Material.values()
                            .filter {
                                it.name.endsWith("_STAINED_GLASS_PANE")
                                        && it != Material.LIME_STAINED_GLASS_PANE
                                        && it != Material.BLACK_STAINED_GLASS_PANE
                            }
                        var renkIndex = 0
                        var sure = 0
                        val maxSure = 30

                        override fun run() {
                            if (!player.isOnline || aktifMenuler[player] !== inv) {
                                cancel()
                                return
                            }

                            ruletSlotlari.forEach { slot ->
                                if (slot == kazananSlot) return@forEach
                                val renk = camRenkleri[renkIndex % camRenkleri.size]
                                val cam = ItemStack(renk).apply {
                                    itemMeta = itemMeta?.apply { setDisplayName(" ") }
                                }
                                inv.setItem(slot, cam)
                            }
                            player.updateInventory()

                            renkIndex++
                            sure++
                            if (sure >= maxSure) {
                                cancel()
                                renkDegistirmeGorev.remove(player)
                                player.closeInventory()
                            }
                        }
                    }.runTaskTimer(plugin, 0L, 1L)
                    renkDegistirmeGorev[player] = renkTask
                }
            }
        }.runTaskTimer(plugin, 0L, 1L)
        return true
    }

    @EventHandler
    fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        if (aktifMenuler[player] != null && e.view.topInventory == aktifMenuler[player]) {
            e.isCancelled = true
        }
    }

    @EventHandler
    fun onClose(e: InventoryCloseEvent) {
        val player = e.player as? Player ?: return
        val inv = aktifMenuler[player] ?: return
        if (e.inventory != inv) return
        finish(player)
    }
    fun finish(player: Player) {
        if (aktifMenuler.remove(player) == null) return
        KasaAcmaListener.setSonAcilis(player, System.currentTimeMillis())
        spinTasks.remove(player)?.cancel()
        sesTekrarlamaGorev.remove(player)?.cancel()
        renkDegistirmeGorev.remove(player)?.cancel()
        val context = contexts.remove(player)
        rewards.remove(player)?.let { if (context != null) player.deliverReward(context, it) else player.giveOrDrop(it) }
        slotIndex.remove(player)
    }
}
