package me.bilolib.bobcase

import me.bilolib.bobcase.sqlite.BobSQLite
import org.bukkit.entity.Player
import java.time.LocalDate
import java.time.ZoneOffset
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import java.sql.DriverManager

object OptionsData {
    private val plugin get() = Bobcase.instance
    private val db get() = BobSQLite.getConnection()
    private fun day() = LocalDate.now(ZoneOffset.UTC).toString()
    data class Reservation(val uuid: String, val day: String)
    data class Stats(val openings: Long, val today: Long, val rewards: Long)
    data class Log(val player: String, val crate: String, val style: String, val item: String, val time: Long, val chance: Double)
    fun init() {
        db.createStatement().use { s ->
            s.executeUpdate("CREATE TABLE IF NOT EXISTS option_openings (uuid TEXT NOT NULL, day TEXT NOT NULL, count INTEGER NOT NULL, PRIMARY KEY(uuid, day))")
            s.executeUpdate("CREATE TABLE IF NOT EXISTS option_reward_log (id INTEGER PRIMARY KEY AUTOINCREMENT, time INTEGER NOT NULL, uuid TEXT NOT NULL, player TEXT NOT NULL, crate TEXT NOT NULL, style TEXT NOT NULL, item TEXT NOT NULL, chance REAL NOT NULL)")
        }
    }
    // Called on the server thread before consumption. Atomic SQLite update also enforces the daily cap.
    fun reserve(player: Player): Reservation? {
        val ticket = Reservation(player.uniqueId.toString(), day())
        val limit = OptionsSettings.dailyLimit()
        val changed = db.prepareStatement("INSERT INTO option_openings(uuid,day,count) VALUES(?,?,1) ON CONFLICT(uuid,day) DO UPDATE SET count=count+1 WHERE ?=0 OR count<?").use { s ->
            s.setString(1,ticket.uuid); s.setString(2,ticket.day); s.setInt(3,limit); s.setInt(4,limit); s.executeUpdate()
        }
        return ticket.takeIf { changed == 1 }
    }
    fun release(ticket: Reservation) {
        try { db.prepareStatement("UPDATE option_openings SET count=count-1 WHERE uuid=? AND day=? AND count>0").use { s -> s.setString(1,ticket.uuid); s.setString(2,ticket.day); s.executeUpdate() } }
        catch (e: Exception) { plugin.logger.warning("Could not release opening reservation: ${e.message}") }
    }
    fun logReward(player: Player, context: RewardContext, item: String, amount: Int, chance: Double) {
        if (!OptionsSettings.bool("logs.enabled")) return
        try {
            db.prepareStatement("INSERT INTO option_reward_log(time,uuid,player,crate,style,item,chance) VALUES(?,?,?,?,?,?,?)").use { s ->
                s.setLong(1,System.currentTimeMillis()); s.setString(2,player.uniqueId.toString()); s.setString(3,player.name); s.setString(4,context.crate); s.setString(5,context.style); s.setString(6,"${amount}x $item"); s.setDouble(7,chance); s.executeUpdate()
            }
            db.createStatement().use { it.executeUpdate("DELETE FROM option_reward_log WHERE id NOT IN (SELECT id FROM option_reward_log ORDER BY id DESC LIMIT 1000)") }
        } catch (e: Exception) { plugin.logger.warning("Reward log failed: ${e.message}") }
    }
    fun stats(): Stats {
        val pair = db.prepareStatement("SELECT COALESCE(SUM(count),0),COALESCE(SUM(CASE WHEN day=? THEN count ELSE 0 END),0) FROM option_openings").use { s -> s.setString(1,day()); s.executeQuery().use { it.next(); it.getLong(1) to it.getLong(2) } }
        val logs = db.createStatement().use { s -> s.executeQuery("SELECT COUNT(*) FROM option_reward_log").use { it.next(); it.getLong(1) } }
        return Stats(pair.first,pair.second,logs)
    }
    fun logs(page: Int): List<Log> = db.prepareStatement("SELECT player,crate,style,item,time,chance FROM option_reward_log ORDER BY id DESC LIMIT 45 OFFSET ?").use { s ->
        s.setInt(1,page * 45); s.executeQuery().use { rs -> buildList { while(rs.next()) add(Log(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getLong(5),rs.getDouble(6))) } }
    }
    private fun folder(plugin: Bobcase) = File(plugin.dataFolder,"backups").apply { mkdirs() }
    private fun marker(plugin: Bobcase) = File(folder(plugin),"restore-pending.txt")
    fun backups() = folder(plugin).listFiles { f -> f.isFile && f.name.matches(Regex("backup-[0-9]+-[a-f0-9-]+\\.db")) }?.sortedByDescending { it.lastModified() }.orEmpty()
    fun backup(): File {
        val file = File(folder(plugin),"backup-${System.currentTimeMillis()}-${UUID.randomUUID()}.db")
        try { db.prepareStatement("VACUUM INTO ?").use { s -> s.setString(1,file.absolutePath); s.execute() }; return file }
        catch (e: Exception) { file.delete(); throw e }
    }
    fun pending() = marker(plugin).takeIf { it.isFile }?.readText()?.trim()
    fun stage(file: File) { require(backups().any { it == file }); marker(plugin).writeText(file.name) }
    fun cancelRestore() { Files.deleteIfExists(marker(plugin).toPath()) }
    // Never replace an open database. A restart is required; preserve the current database first.
    fun applyPending(plugin: Bobcase) {
        val mark = marker(plugin)
        if (!mark.isFile) return
        val name = mark.readText().trim()
        require(name.matches(Regex("backup-[0-9]+-[a-f0-9-]+\\.db"))) { "Invalid restore marker" }
        val source = File(folder(plugin),name)
        require(source.isFile && source.length() > 0) { "Missing restore backup" }
        // Read-only integrity check before touching the live file.
        DriverManager.getConnection("jdbc:sqlite:${source.toURI()}?mode=ro").use { checkDb ->
            checkDb.createStatement().use { stmt ->
                stmt.executeQuery("PRAGMA quick_check").use { rs -> require(rs.next() && rs.getString(1) == "ok") { "Backup integrity check failed" } }
                stmt.executeQuery("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='kasalar'").use { rs -> require(rs.next() && rs.getInt(1) == 1) { "Not a BOBCASE database" } }
            }
        }
        val dest = File(plugin.dataFolder,"kasalar.db")
        require(!File(dest.path+"-wal").exists() && !File(dest.path+"-journal").exists()) { "SQLite recovery required before restore; cancel marker and start normally first" }
        val tmp = File(plugin.dataFolder,"kasalar.restore.tmp")
        if(dest.exists()) Files.copy(dest.toPath(), File(folder(plugin),"backup-${System.currentTimeMillis()}-${UUID.randomUUID()}.db").toPath())
        Files.copy(source.toPath(),tmp.toPath(),StandardCopyOption.REPLACE_EXISTING)
        Files.move(tmp.toPath(),dest.toPath(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE)
        Files.delete(mark.toPath())
        plugin.logger.info("Restored database from $name")
    }
}
