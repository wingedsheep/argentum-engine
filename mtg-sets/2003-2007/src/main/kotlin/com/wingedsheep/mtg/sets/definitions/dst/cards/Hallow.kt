package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Hallow = card("Hallow") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage target spell would deal this turn. You gain life equal to the damage prevented " +
        "this way."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.PreventDamage(
            target = t,
            direction = PreventionDirection.FromTarget,
            gainLifeFromPrevented = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"Bend with the storm, then reply in kind.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80fe80a0-cb3d-48bc-b67e-2e2253cfee14.jpg?1783944454"
    }
}
