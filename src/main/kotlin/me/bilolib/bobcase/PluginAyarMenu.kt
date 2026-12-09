package me.bilolib.bobcase

import me.bilolib.bobcase.sqlite.BobSQLite
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.player.AsyncPlayerChatEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.io.File
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

object PluginAyarMenu : Listener {
    private data class Action(val left: () -> Unit, val right: (() -> Unit)? = null)
    private data class View(val inv: Inventory, val actions: MutableMap<Int, Action> = mutableMapOf())
    private data class Prompt(val accept: (String) -> Boolean, val returnTo: () -> Unit)
    private val views = mutableMapOf<UUID, View>()
    private val pending = ConcurrentHashMap<UUID, Prompt>()
    private val plugin get() = Bobcase.instance
    private fun msg(key: String, vararg args: Pair<String, Any>) = LangManager.msg(key, *args)
    private fun menu(player: Player, title: String, back: () -> Unit): View {
        val v = View(BobGui.create(54, msg(title), "options"))
        button(v, 53, Material.ARROW, "back_button", action = back)
        return v
    }
    private fun button(v: View, slot: Int, material: Material, key: String, lore: List<String> = emptyList(), right: (() -> Unit)? = null, action: () -> Unit) {
        raw(v, slot, material, msg(key), lore, right, action)
    }
    private fun raw(v: View, slot: Int, material: Material, title: String, lore: List<String> = emptyList(), right: (() -> Unit)? = null, action: () -> Unit) {
        v.inv.setItem(slot, ItemStack(material).apply { itemMeta = itemMeta?.apply { setDisplayName(title); this.lore = lore } })
        v.actions[slot] = Action(action, right)
    }
    private fun show(p: Player, v: View) {
        if (!p.hasPermission("bobcase.admin")) return
        val colors = MenuRenkAyarMenu.getCamlar(p)
        for (i in 0 until v.inv.size) if (v.inv.getItem(i) == null) v.inv.setItem(i, ItemStack(colors.random()).apply { itemMeta = itemMeta?.apply { setDisplayName(" ") } })
        p.openInventory(v.inv)
        if (p.openInventory.topInventory === v.inv) views[p.uniqueId] = v
    }
    private fun state(value: Any) = msg("options_current", "value" to value)
    private fun enabled(value: Boolean) = msg(if (value) "options_on" else "options_off")
    private fun toggle(p: Player, v: View, slot: Int, mat: Material, title: String, key: String, fallback: Boolean = true, reopen: () -> Unit) {
        button(v, slot, mat, title, listOf(state(enabled(OptionsSettings.bool(key, fallback))))) {
            OptionsSettings.set(key, !OptionsSettings.bool(key, fallback)); reopen()
        }
    }
    private fun prompt(p: Player, text: String, reopen: () -> Unit, accept: (String) -> Boolean) {
        p.closeInventory(); plugin.cancelAdminPrompts(p)
        pending[p.uniqueId] = Prompt(accept, reopen)
        p.sendMessage(text); p.sendMessage(msg("options_prompt_cancel"))
    }
    private fun number(p: Player, key: String, min: Double, max: Double, integer: Boolean, reopen: () -> Unit) {
        prompt(p, msg("options_number_prompt", "min" to min, "max" to max), reopen) { text ->
            val n = text.replace(',', '.').toDoubleOrNull()
            if (n == null || !n.isFinite() || n !in min..max || (integer && n % 1 != 0.0)) false
            else { OptionsSettings.set(key, if (integer) n.toInt() else n); true }
        }
    }
    fun ac(p: Player) {
        val v = menu(p, "menu_options_title") { BobcaseMenu.openMenu(p) }
        button(v, 10, Material.CLOCK, "case_cooldown_time", listOf(msg("case_cooldown_time_lore", "time" to KasaAcmaListener.DELAY_MS / 1000))) {
            prompt(p, msg("enter_new_delay_time"), { ac(p) }) { text ->
                val seconds = text.toIntOrNull()
                if (seconds == null || seconds !in 0..60) false else { BobSQLite.setDelay(seconds * 1000L); KasaAcmaListener.setDelay(seconds * 1000L); true }
            }
        }
        button(v, 12, Material.PAINTING, "options_theme") { themes(p) }
        button(v, 14, Material.BOOK, "options_language") { language(p) }
        button(v, 16, Material.NOTE_BLOCK, "options_sounds") { sounds(p) }
        button(v, 19, Material.BELL, "options_announcements") { announcements(p) }
        button(v, 21, Material.SHIELD, "options_security") { security(p) }
        button(v, 23, Material.GRASS_BLOCK, "options_worlds") { worlds(p,0) }
        button(v, 25, Material.CHEST, "options_database") { database(p) }
        button(v, 28, Material.WRITABLE_BOOK, "options_messages") { messages(p,0) }
        button(v, 30, Material.PAPER, "options_logs") { logsMenu(p) }
        button(v, 32, Material.COMPARATOR, "options_advanced") { advanced(p) }
        button(v, 34, Material.EMERALD, "options_statistics") { statistics(p) }
        button(v, 49, Material.REDSTONE, "options_reload") { plugin.reloadPlugin(p); ac(p) }
        show(p,v)
    }
    private fun language(p: Player) {
        val v = menu(p, "options_language") { ac(p) }
        val languages = listOf(
            "en" to "English",
            "tr" to "Türkçe",
            "de" to "Deutsch",
            "fr" to "Français",
            "es" to "Español",
            "pt_BR" to "Português (Brasil)",
            "ru" to "Русский",
            "zh_CN" to "简体中文",
            "ja" to "日本語",
            "it" to "Italiano"
        )
        val active = plugin.config.getString("language", "en") ?: "en"
        languages.forEachIndexed { i, (code, name) ->
            val slot = 11 + (i / 5) * 9 + i % 5
            val selected = active == code
            val icon = if (selected) Material.ENCHANTED_BOOK else Material.BOOK
            val lore = if (selected) listOf(msg("selected"), state(code)) else listOf(state(active))
            raw(v, slot, icon, name, lore) {
                plugin.config.set("language", code)
                plugin.saveConfig()
                LangManager.reloadLanguage(plugin)
                language(p)
            }
        }
        show(p, v)
    }
    private fun themes(p: Player) {
        val v = menu(p, "options_theme") { ac(p) }
        val icons = mapOf(
            "personal" to Material.PAINTING,
            "dark" to Material.COAL,
            "ocean" to Material.HEART_OF_THE_SEA,
            "forest" to Material.OAK_SAPLING,
            "royal" to Material.AMETHYST_SHARD,
            "classic" to Material.QUARTZ
        )
        OptionsSettings.themes.entries.forEachIndexed { i, (key, _) ->
            button(v, 10+i, icons[key] ?: Material.PAPER, "options_theme_$key", listOf(state(OptionsSettings.text("theme.global", "personal")))) {
                OptionsSettings.set("theme.global", key); themes(p)
            }
        }
        button(v, 31, Material.COMPASS, "menu_color_settings", listOf(msg("options_personal_hint"))) { MenuRenkAyarMenu.ac(p) }
        show(p, v)
    }
    private fun sounds(p: Player) {
        val v = menu(p,"options_sounds") { ac(p) }
        toggle(p,v,10,Material.NOTE_BLOCK,"options_sounds_toggle","sounds.enabled") { sounds(p) }
        listOf("tick" to "stone_button","win" to "pling","scratch" to "lever").forEachIndexed { i,(key,def) ->
            val choices = OptionsSettings.sounds.keys.toList()
            val current = OptionsSettings.text("sounds.$key",def)
            button(v,12+i*2,Material.JUKEBOX,"options_sound_$key",listOf(state(current),msg("options_cycle"))) {
                val next = choices[(choices.indexOf(current)+1)%choices.size]; OptionsSettings.set("sounds.$key",next); OptionsSettings.play(p,key); sounds(p)
            }
        }
        button(v,31,Material.COMPARATOR,"options_volume",listOf(state(OptionsSettings.number("sounds.volume",1.0)))) { number(p,"sounds.volume",0.0,1.0,false) { sounds(p) } }
        show(p,v)
    }
    private fun announcements(p: Player) {
        val v=menu(p,"options_announcements") { ac(p) }
        toggle(p,v,11,Material.BELL,"options_announcements_toggle","announcements.enabled",false) { announcements(p) }
        button(v,15,Material.PAPER,"options_threshold",listOf(state(OptionsSettings.number("announcements.threshold",5.0)),msg("options_draw_hint"))) { number(p,"announcements.threshold",0.0,100.0,false) { announcements(p) } }
        show(p,v)
    }
    private fun security(p: Player) {
        val v=menu(p,"options_security") { ac(p) }
        button(v,10,Material.CLOCK,"options_daily",listOf(state(OptionsSettings.dailyLimit()),msg("options_daily_hint"))) { number(p,"security.daily-limit",0.0,100000.0,true) { security(p) } }
        toggle(p,v,13,Material.SHIELD,"options_offhand","security.offhand") { security(p) }
        toggle(p,v,16,Material.DIAMOND,"options_creative","security.creative") { security(p) }
        raw(v,31,Material.IRON_DOOR,msg("options_protection"),listOf(msg("options_protection_hint"))) {}
        show(p,v)
    }
    private fun worlds(p: Player, requested: Int) {
        val names=(Bukkit.getWorlds().map { it.name } + OptionsSettings.worlds()).distinct().sorted()
        val page=requested.coerceIn(0,((names.size-1).coerceAtLeast(0))/36)
        val v=menu(p,"options_worlds") { ac(p) }
        toggle(p,v,45,Material.LEVER,"options_world_restrict","worlds.restricted",false) { worlds(p,page) }
        names.drop(page*36).take(36).forEachIndexed { slot,name ->
            val allowed=name in OptionsSettings.worlds()
            raw(v,slot,if(allowed) Material.LIME_WOOL else Material.RED_WOOL,name,listOf(state(enabled(allowed)))) {
                val list=OptionsSettings.worlds().toMutableSet(); if(!list.add(name)) list.remove(name); OptionsSettings.set("worlds.allowed",list.toList()); worlds(p,page)
            }
        }
        if(page>0) button(v,48,Material.ARROW,"previous_page") { worlds(p,page-1) }
        if((page+1)*36<names.size) button(v,50,Material.ARROW,"next_page") { worlds(p,page+1) }
        show(p,v)
    }
    private fun database(p: Player) {
        val v=menu(p,"options_database") { ac(p) }
        button(v,10,Material.CHEST,"options_backup",listOf(msg("options_backup_hint"))) { val f=OptionsData.backup(); p.sendMessage(msg("options_backup_done","file" to f.name)); database(p) }
        button(v,13,Material.ENDER_CHEST,"options_restore",listOf(msg("options_restore_hint"))) { backups(p,0) }
        button(v,16,Material.BARRIER,"options_restore_cancel",listOf(state(OptionsData.pending() ?: "-"))) { OptionsData.cancelRestore(); database(p) }
        raw(v,31,Material.PAPER,"SQLite",listOf("kasalar.db")) {}
        show(p,v)
    }
    private fun backups(p: Player, requested: Int) {
        val files=OptionsData.backups(); val page=requested.coerceIn(0,((files.size-1).coerceAtLeast(0))/45)
        val v=menu(p,"options_restore") { database(p) }
        files.drop(page*45).take(45).forEachIndexed { slot,f -> raw(v,slot,Material.PAPER,f.name,listOf(Instant.ofEpochMilli(f.lastModified()).toString())) { confirmRestore(p,f,page) } }
        if(page>0) button(v,48,Material.ARROW,"previous_page") { backups(p,page-1) }
        if((page+1)*45<files.size) button(v,50,Material.ARROW,"next_page") { backups(p,page+1) }
        show(p,v)
    }
    private fun confirmRestore(p: Player,f: File,page: Int) {
        val v=menu(p,"options_restore_confirm") { backups(p,page) }
        button(v,13,Material.REDSTONE_BLOCK,"options_restore_confirm",listOf(f.name,msg("options_restore_hint"))) { OptionsData.stage(f); p.sendMessage(msg("options_restore_staged")); database(p) }
        show(p,v)
    }
    private fun messages(p: Player, requested: Int) {
        val keys=LangManager.editableKeys(); val page=requested.coerceIn(0,((keys.size-1).coerceAtLeast(0))/45)
        val v=menu(p,"options_messages") { ac(p) }
        keys.drop(page*45).take(45).forEachIndexed { slot,key ->
            raw(v,slot,Material.PAPER,key,listOf(LangManager.msg(key),msg("options_message_hint")),right={ LangManager.resetMessage(plugin,key); messages(p,page) }) {
                val lang=plugin.config.getString("language","en")
                prompt(p,msg("options_message_prompt","key" to key),{ messages(p,page) }) { text ->
                    if (lang!=plugin.config.getString("language","en") || text.length !in 1..256 || !LangManager.validMessage(key,text)) false
                    else { LangManager.setMessage(plugin,key,text); true }
                }
            }
        }
        if(page>0) button(v,48,Material.ARROW,"previous_page") { messages(p,page-1) }
        if((page+1)*45<keys.size) button(v,50,Material.ARROW,"next_page") { messages(p,page+1) }
        show(p,v)
    }
    private fun logsMenu(p: Player) {
        val v=menu(p,"options_logs") { ac(p) }
        toggle(p,v,11,Material.LEVER,"options_logs_toggle","logs.enabled") { logsMenu(p) }
        button(v,15,Material.BOOK,"options_history",listOf(msg("options_history_hint"))) { history(p,0) }
        show(p,v)
    }
    private fun history(p: Player, page: Int) {
        val v=menu(p,"options_history") { logsMenu(p) }
        val rows=OptionsData.logs(page)
        rows.forEachIndexed { slot,row -> raw(v,slot,Material.PAPER,row.item,listOf(row.player,row.crate,row.style,Instant.ofEpochMilli(row.time).toString(),"${row.chance}%")) {} }
        if(page>0) button(v,48,Material.ARROW,"previous_page") { history(p,page-1) }
        if(rows.size==45 && OptionsData.logs(page+1).isNotEmpty()) button(v,50,Material.ARROW,"next_page") { history(p,page+1) }
        show(p,v)
    }
    private fun advanced(p: Player) {
        val v=menu(p,"options_advanced") { ac(p) }
        toggle(p,v,10,Material.SPYGLASS,"options_preview","advanced.preview") { advanced(p) }
        toggle(p,v,13,Material.ZOMBIE_HEAD,"options_mob_drops","advanced.mob-drops") { advanced(p) }
        toggle(p,v,16,Material.IRON_PICKAXE,"options_block_drops","advanced.block-drops") { advanced(p) }
        show(p,v)
    }
    private fun statistics(p: Player) {
        val s=OptionsData.stats(); val v=menu(p,"options_statistics") { ac(p) }
        raw(v,10,Material.CHEST,msg("options_stat_crates"),listOf(state(Bobcase.kasalar.size))) {}
        raw(v,12,Material.CLOCK,msg("options_stat_total"),listOf(state(s.openings))) {}
        raw(v,14,Material.PAPER,msg("options_stat_today"),listOf(state(s.today))) {}
        raw(v,16,Material.EMERALD,msg("options_stat_rewards"),listOf(state(s.rewards))) {}
        show(p,v)
    }
    @EventHandler fun click(e: InventoryClickEvent) {
        val p=e.whoClicked as? Player ?: return; val v=views[p.uniqueId] ?: return
        if(v.inv !== e.view.topInventory) return
        e.isCancelled=true
        if(!p.hasPermission("bobcase.admin")) return
        val action=v.actions[e.rawSlot] ?: return
        val run=when { e.click.isLeftClick -> action.left; e.click.isRightClick -> action.right; else -> null } ?: return
        Bukkit.getScheduler().runTask(plugin,Runnable {
            if(views[p.uniqueId] !== v || !p.hasPermission("bobcase.admin")) return@Runnable
            try { run() } catch(ex: Exception) { plugin.logger.warning("Options action failed: ${ex.message}"); p.sendMessage(msg("options_error")) }
        })
    }
    @EventHandler fun chat(e: AsyncPlayerChatEvent) {
        val p=e.player; val request=pending[p.uniqueId] ?: return; e.isCancelled=true; val text=e.message.trim()
        Bukkit.getScheduler().runTask(plugin,Runnable {
            if(pending[p.uniqueId] !== request || !p.isOnline || !p.hasPermission("bobcase.admin")) return@Runnable
            if(text.equals("cancel",true) || text.equals("iptal",true)) { pending.remove(p.uniqueId); request.returnTo(); return@Runnable }
            try { if(request.accept(text)) { pending.remove(p.uniqueId); p.sendMessage(msg("options_saved")); request.returnTo() } else p.sendMessage(msg("options_invalid")) }
            catch(ex: Exception) { plugin.logger.warning("Options input failed: ${ex.message}"); p.sendMessage(msg("options_error")) }
        })
    }
    @EventHandler fun close(e: InventoryCloseEvent) { if(views[e.player.uniqueId]?.inv === e.inventory) views.remove(e.player.uniqueId) }
    @EventHandler fun quit(e: PlayerQuitEvent) { pending.remove(e.player.uniqueId); views.remove(e.player.uniqueId) }
    fun cancelPending(p: Player) { pending.remove(p.uniqueId) }
}
