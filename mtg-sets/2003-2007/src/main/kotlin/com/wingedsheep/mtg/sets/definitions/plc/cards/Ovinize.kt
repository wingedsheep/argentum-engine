package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ovinize
 * {1}{U}
 * Instant
 *
 * Until end of turn, target creature loses all abilities and has base power and toughness 0/1.
 *
 * [Effects.RemoveAllAbilities] is Layer 6, so abilities gained later are kept;
 * [Effects.SetBasePowerAndToughness] is Layer 7b, so counters and pumps still apply on top.
 */
val Ovinize = card("Ovinize") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature loses all abilities and has base power and toughness 0/1."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveAllAbilities(creature, Duration.EndOfTurn) then
            Effects.SetBasePowerAndToughness(0, 1, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Terese Nielsen"
        flavorText = "\"You wish for me to cow your enemies? I can do better than that . . . .\"\n—Teferi, second-level student"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a985cfb0-6bae-4b1c-902e-d9d7a1aeec61.jpg?1783943158"
        ruling("2022-12-08", "Ovinize overwrites all previous effects that set the creature's base power and toughness to specific values. Any power- or toughness-setting effects that start to apply after Ovinize resolves will overwrite this effect.")
        ruling("2022-12-08", "Effects that modify a creature's power and/or toughness without setting them to specific values will apply to the creature no matter when those effects began. The same is true for counters that change the creature's power and/or toughness.")
        ruling("2022-12-08", "If the affected creature gains an ability after Ovinize resolves, it will keep that ability.")
    }
}
