package me.bilolib.bobcase

import me.bilolib.bobcase.menu.KasaAnimasyonAyarMenu

import me.bilolib.bobcase.menu.KazikazanMenu
import me.bilolib.bobcase.sqlite.BobSQLite
import me.bilolib.bobcase.sqlite.MenuRenkDAO
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin


class Bobcase : JavaPlugin() {

    companion object {
        lateinit var instance: Bobcase
            private set

        val kasalar = mutableMapOf<String, Kasa>()
    }

    fun cancelAdminPrompts(player: Player) {
        SansAyarListener.cancelPending(player)
        SansDusurmeListener.cancelPending(player)
        KasaOlusturmaListener.cancelPending(player)
        PermAyarListener.cancelPending(player)
        PluginAyarMenu.cancelPending(player)
    }

    override fun onEnable() {
        instance = this

        saveDefaultConfig()
        LangManager.loadLanguage(this)

        // Veritabanı başlat
        OptionsData.applyPending(this)
        BobSQLite.baslat(this)
        OptionsData.init()
        KasaAcmaListener.setDelay(BobSQLite.getDelay())

        // Kasa verilerini yükle
        val loaded = KasaDAO.kasaYukle()
        kasalar.clear()
        kasalar.putAll(loaded)

        // Renk verilerini yükle
        val tumRenkler = MenuRenkDAO.tumCamRenkleriniYukle()
        for ((uuid, camList) in tumRenkler) {
            MenuRenkAyarMenu.renkKayitYukle(uuid, camList)
        }

        // /bobcase komutu
        getCommand("bobcase")?.setExecutor { sender, _, _, args ->
            if (!sender.hasPermission("bobcase.admin")) {
                sender.sendMessage(LangManager.msg("no_permission"))
                return@setExecutor true
            }

            if (args.isNotEmpty() && args[0].equals("reload", ignoreCase = true)) {
                reloadPlugin(sender)
                return@setExecutor true
            }

            if (sender is Player) {
                cancelAdminPrompts(sender)
                BobcaseMenu.openMenu(sender)
            } else {
                sender.sendMessage(LangManager.msg("only_players"))
            }
            true
        }

        // Event kayıtları
        val pm = server.pluginManager
        listOf(
            BobGui,
            BobCaseEvent,
            BobcaseMenu,
            KasaOlusturmaListener,
            KasaAyarMenu,
            KasaEsyaEkleMenu,
            KasalarListMenu,
            KasaAcmaListener,
            SansAyarListener,
            KasaItemMenu,
            DusurmeAyarMenu,
            SansDusurmeListener,
            KasaOnizlemeMenu,
            PermAyarListener,
            PluginAyarMenu,
            MenuRenkAyarMenu,
            KasaAnimasyonAyarMenu,
            CsgoAnimasyon,
            RuletKasa,
            KazikazanMenu
        ).forEach { pm.registerEvents(it, this) }
    }

    override fun onDisable() {
        server.onlinePlayers.forEach { player ->
            cancelAdminPrompts(player)
            CsgoAnimasyon.finish(player)
            RuletKasa.finish(player)
            KazikazanMenu.finish(player)
            if (BobGui.owns(player.openInventory.topInventory)) player.closeInventory()
        }
        BobSQLite.kapat()
    }

    fun reloadPlugin(sender: CommandSender) {
        reloadConfig()
        LangManager.reloadLanguage(this)
        KasaAcmaListener.setDelay(BobSQLite.getDelay())
        sender.sendMessage(LangManager.msg("plugin_reloaded"))
    }
}