package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SuffocatingBlast = card("Suffocating Blast") {
    manaCost = "{1}{U}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Counter target spell and Suffocating Blast deals 3 damage to target creature."

    spell {
        target(TargetFilter.SpellOnStack)
        val creature = target(TargetFilter.Creature)
        effect = Effects.CounterSpell() then Effects.DealDamage(3, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2a70297-2a7b-4a0c-ace5-cd61bfe6dafd.jpg?1783945329"
    }
}
