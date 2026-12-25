package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Humble = card("Humble") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature loses all abilities and has base power and toughness 0/1."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.RemoveAllAbilities(t) then Effects.SetBasePowerAndToughness(0, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Val Mayerik"
        flavorText = "\"It is not your place to rule, Radiant. It may not even be mine.\"\n—Serra"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01383c7f-685f-4e77-a143-8418fe1fe436.jpg?1783946373"
        ruling("2016-06-08", "Humble overwrites all previous effects that set the creature’s base power and toughness to specific values. Any power- or toughness-setting effects that start to apply after Humble resolves will overwrite this effect.")
        ruling("2016-06-08", "Effects that modify a creature’s power and/or toughness, such as the effect of Seal of Strength, will apply to the creature no matter when they started to take effect. The same is true for any counters that change its power and/or toughness and effects that switch its power and toughness.")
        ruling("2016-06-08", "If the affected creature gains an ability after Humble resolves, it will keep that ability.")
        ruling("2016-06-08", "Humble doesn’t counter abilities that have already triggered or been activated. In particular, casting this spell won’t stop a creature’s ability that says “At the beginning of your upkeep,” “When this creature enters the battlefield,” or similar from triggering.")
    }
}
