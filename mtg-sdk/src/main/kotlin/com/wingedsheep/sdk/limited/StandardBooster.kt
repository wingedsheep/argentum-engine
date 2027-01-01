package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import kotlin.random.Random

/**
 * Standard 15-card booster: N commons + N uncommons + 1 rare slot, with the
 * rare slot upgraded to a mythic with [mythicChance] when mythics exist.
 *
 * No card name is duplicated within a single pack.
 *
 * @property commonOfEachColorChance How often a pack is sure to hold a common of each color; the other packs draw
 *   their commons independently, and some of those hold all five anyway. Either way each common opens equally often.
 *   Print sheets lay commons out in repeating color orders and a pack takes neighbors, so paper packs miss a color far
 *   less often than independent draws do. How much less differs per set, so a set passes the chance that brings its
 *   packs to the rate its published print runs give: (paper - independent) / (1 - independent). The default fits the
 *   many sets whose runs give all five colors in nearly every pack.
 */
data class StandardBooster(
    val commons: Int = 11,
    val uncommons: Int = 3,
    val rares: Int = 1,
    val mythicChance: Double = 0.125,
    val commonOfEachColorChance: Double = 1.0,
) : RarityCountBooster {

    init {
        require(commonOfEachColorChance in 0.0..1.0) { "commonOfEachColorChance must be a probability" }
        require(commonOfEachColorChance == 0.0 || commons >= Color.entries.size) {
            "$commons commons can't hold one of each color"
        }
    }

    override val rareSlots: Int get() = rares

    override fun withRareSlotAsUncommon(): StandardBooster {
        require(rares > 0) { "No rare slot to trade" }
        return copy(uncommons = uncommons + 1, rares = rares - 1)
    }

    override fun generate(pool: List<CardDefinition>, random: Random): List<CardDefinition> {
        val picker = RarityPicker(pool, random)
        val booster = mutableListOf<CardDefinition>()

        if (random.nextDouble() < commonOfEachColorChance) booster += pickColorBalancedCommons(picker, pool, random)
        repeat(commons - booster.size) { picker.pick(Rarity.COMMON)?.let(booster::add) }
        repeat(uncommons) { picker.pick(Rarity.UNCOMMON)?.let(booster::add) }
        repeat(rares) {
            val card = picker.pickRareOrMythic(mythicChance)
                ?: picker.pick(Rarity.UNCOMMON)
                ?: picker.pick(Rarity.COMMON)
                ?: throw IllegalStateException("No cards available for booster generation")
            booster.add(card)
        }
        return booster
    }

    /**
     * One common of each single color, then the rest of the [commons]. A color with n of the N commons should
     * open commons × n / N times a pack; the guaranteed one is part of that, and the later slots roll the color
     * for what is left. Commons of no color or of several are one more group, with nothing guaranteed.
     */
    private fun pickColorBalancedCommons(picker: RarityPicker, pool: List<CardDefinition>, random: Random): List<CardDefinition> {
        val groups = pool.filter { it.metadata.rarity == Rarity.COMMON }.groupBy { it.colors.singleOrNull() }
        val total = groups.values.sumOf { it.size }
        val colors = Color.entries.filter { it in groups }
        val picked = colors.mapNotNull { color -> picker.pick(Rarity.COMMON) { it.colors.singleOrNull() == color } }
        // Counted in N-ths of a card, so the weights stay whole.
        return picked + List(commons - picked.size) {
            val color = weightedPick(groups.keys.toList(), random) { commons * groups.getValue(it).size - if (it != null) total else 0 }
            picker.pick(Rarity.COMMON) { it.colors.singleOrNull() == color }
        }.filterNotNull()
    }
}
