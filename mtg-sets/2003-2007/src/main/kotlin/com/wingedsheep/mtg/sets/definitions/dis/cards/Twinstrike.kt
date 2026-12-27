package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Twinstrike = card("Twinstrike") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Twinstrike deals 2 damage to each of two target creatures.\n" +
        "Hellbent — Destroy those creatures instead if you have no cards in hand."

    spell {
        targets(TargetFilter.Creature, count = 2)
        effect = Effects.If(
            condition = Conditions.EmptyHand,
            // One collection, so both are destroyed at once.
            then = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) },
            otherwise = Effects.ForEachTarget(Effects.DealDamage(2, EffectTarget.ContextTarget(0)))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Christopher Rush"
        flavorText = "They're dying left and right."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dfc8ebe-58f4-450f-abdc-8d558f6f5551.jpg?1783943393"
    }
}
