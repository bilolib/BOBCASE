package me.bilolib.bobcase

import org.bukkit.ChatColor
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.io.InputStreamReader

object LangManager {
    lateinit var dilDosyasi: YamlConfiguration
        private set
    private lateinit var defaults: YamlConfiguration
    private lateinit var activeFile: File
    private fun readBundled(plugin: Bobcase, code: String): YamlConfiguration? = plugin.getResource("lang/$code.yml")?.use { stream -> InputStreamReader(stream, Charsets.UTF_8).use { YamlConfiguration.loadConfiguration(it) } }
    fun loadLanguage(plugin: Bobcase) {
        val lang = (plugin.config.getString("language") ?: "en").takeIf { it.matches(Regex("[a-zA-Z0-9_-]{1,20}")) } ?: "en"
        val folder = File(plugin.dataFolder,"lang").apply { mkdirs() }
        activeFile = File(folder,"$lang.yml")
        val english = readBundled(plugin,"en") ?: error("Missing English language resource")
        defaults = readBundled(plugin,lang) ?: english
        if (defaults !== english) defaults.setDefaults(english)
        if (!activeFile.exists()) defaults.save(activeFile)
        dilDosyasi = YamlConfiguration.loadConfiguration(activeFile)
        dilDosyasi.setDefaults(defaults)
    }
    fun reloadLanguage(plugin: Bobcase) = loadLanguage(plugin)
    fun editableKeys() = defaults.getKeys(true).filter { defaults.isString(it) && it !in setOf("cancel_keyword", "chance_prefix_raw") }.sorted()
    private val placeholders = Regex("\\{[a-zA-Z_]+}|%[a-zA-Z_]+%")
    fun validMessage(key: String,text: String): Boolean = key in editableKeys() && placeholders.findAll(defaults.getString(key).orEmpty()).map { it.value }.toSet() == placeholders.findAll(text).map { it.value }.toSet()
    fun setMessage(plugin: Bobcase,key: String,text: String) { require(validMessage(key,text)); dilDosyasi.set(key,text); dilDosyasi.save(activeFile); loadLanguage(plugin) }
    fun resetMessage(plugin: Bobcase,key: String) { require(key in editableKeys()); dilDosyasi.set(key,null); dilDosyasi.save(activeFile); loadLanguage(plugin) }
    fun msg(key: String, vararg args: Pair<String, Any>): String {
        var raw = dilDosyasi.getString(key) ?: "&c[key: $key]"
        for ((k,v) in args) raw = raw.replace("{$k}",v.toString())
        return ChatColor.translateAlternateColorCodes('&',raw)
    }
}
