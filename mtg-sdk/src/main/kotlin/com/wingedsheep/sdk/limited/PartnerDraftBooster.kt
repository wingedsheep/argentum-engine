package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PartnerKind
import kotlin.random.Random

/**
 * Battlebond's draft sheets (https://mtg.wtf/pack/bbd-draft). An uncommon pair replaces two
 * uncommons, a rare or mythic pair replaces the rare and an uncommon, and a foil pair replaces
 * a common and an uncommon. The wildcard uses the foil sheet, including basics, without visual
 * treatments. Compose with [LandSlotBooster] for the guaranteed basic.
 */
data class PartnerDraftBooster(val basicLands: List<CardDefinition>) : BoosterStrategy {
    override fun generate(pool: List<CardDefinition>, random: Random): List<CardDefinition> {
        val (partners, regular) = pool.partition { it.partnerName() != null }
        val byName = partners.associateBy { it.name }
        val layout = layout(random)
        // Both halves must survive the host's ban list. If none of the rolled rarity remain,
        // fill the original slots as an ordinary pack. Never put a lone partner on another sheet.
        val first = partners.filter {
            it.metadata.rarity == layout.pair && it.partnerName()?.let(byName::containsKey) == true
        }.randomOrNull(random)
        val paired = first != null
        val rarePair = paired && !layout.foilPair && layout.pair != Rarity.UNCOMMON
        val uncommonPair = paired && !layout.foilPair && layout.pair == Rarity.UNCOMMON
        val wildcard = layout.wildcard
        val picker = RarityPicker(regular, random)
        val commons = regular.filter { it.metadata.rarity == Rarity.COMMON }
        return buildList<CardDefinition> {
            // Balance the common sheet across all five colors.
            for (color in Color.entries) {
                val card = commons.filter { it.colors.singleOrNull() == color }.randomOrNull(random) ?: continue
                add(card)
                picker.markUsed(card.name)
            }
            val commonCount = if (wildcard || paired && layout.foilPair) 9 else 10
            repeat(commonCount - size) { picker.pick(Rarity.COMMON)?.let(::add) }
            val uncommonCount = when {
                uncommonPair -> 1
                paired -> 2
                else -> 3
            }
            repeat(uncommonCount) { picker.pick(Rarity.UNCOMMON)?.let(::add) }
            if (first != null) {
                add(first)
                add(byName.getValue(checkNotNull(first.partnerName())))
            }
            if (!rarePair) picker.pickRareOrMythic(13.0 / 99)?.let(::add)
            if (wildcard) {
                val used = mapTo(hashSetOf()) { it.name }
                val foil = RarityPicker(regular + basicLands, random, used)
                foil.pickWeighted(foilWeights)?.let(::add)
            }
        }
    }

    private fun CardDefinition.partnerName(): String? = keywordAbilities.firstNotNullOfOrNull {
        ((it as? KeywordAbility.Partner)?.kind as? PartnerKind.With)?.name
    }

    private data class Layout(val pair: Rarity? = null, val foilPair: Boolean = false, val wildcard: Boolean = false)

    // Weights out of 62,062 packs, summed over the five uncommon, five rare and one mythic pair.
    // Ordinary foil wildcards can appear alongside a nonfoil pair, never alongside a foil pair.
    private fun layout(random: Random): Layout = when (val roll = random.nextInt(62062)) {
        in 0 until 40920 -> Layout(wildcard = roll < 11935)
        in 40920 until 54560 -> Layout(Rarity.UNCOMMON, wildcard = random.nextInt(4) == 0)
        in 54560 until 60760 -> Layout(Rarity.RARE, wildcard = random.nextInt(4) == 0)
        in 60760 until 61380 -> Layout(Rarity.MYTHIC, wildcard = random.nextInt(4) == 0)
        in 61380 until 61820 -> Layout(Rarity.UNCOMMON, foilPair = true)
        in 61820 until 62040 -> Layout(Rarity.RARE, foilPair = true)
        else -> Layout(Rarity.MYTHIC, foilPair = true)
    }

    private companion object {
        val foilWeights = mapOf(
            Rarity.COMMON to 0.60, Rarity.UNCOMMON to 0.25,
            Rarity.RARE to 0.15 * 86 / 99, Rarity.MYTHIC to 0.15 * 13 / 99,
        )
    }
}
