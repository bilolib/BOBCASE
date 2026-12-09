package me.bilolib.bobcase

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

// GUI decorations are added only to display clones, never to stored rewards.
fun ItemStack.cleanReward(): ItemStack = clone()

fun List<KasaEsya>.weightedReward(): ItemStack? =
    ChanceMath.select(map { it.sans })?.let { get(it).item.cleanReward() }

fun Player.giveOrDrop(item: ItemStack) {
    inventory.addItem(item.clone()).values.forEach { world.dropItemNaturally(location, it) }
}
