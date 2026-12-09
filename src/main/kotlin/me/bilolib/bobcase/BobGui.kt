package me.bilolib.bobcase

import org.bukkit.Bukkit
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.EventPriority

object BobGui : Listener {
    private class Holder(val kind: String) : InventoryHolder {
        lateinit var menu: Inventory
        override fun getInventory(): Inventory = menu
    }
    fun create(size: Int, title: String, kind: String = ""): Inventory {
        val holder = Holder(kind)
        return Bukkit.createInventory(holder, size, title).also { holder.menu = it }
    }
    fun owns(inv: Inventory): Boolean = inv.holder is Holder
    fun isKind(inv: Inventory, kind: String): Boolean = (inv.holder as? Holder)?.kind == kind
    @EventHandler(priority = EventPriority.HIGHEST) fun onClick(e: InventoryClickEvent) {
        if (owns(e.view.topInventory)) e.isCancelled = true
    }
    @EventHandler(priority = EventPriority.HIGHEST) fun onDrag(e: InventoryDragEvent) {
        if (owns(e.view.topInventory)) e.isCancelled = true
    }
}
