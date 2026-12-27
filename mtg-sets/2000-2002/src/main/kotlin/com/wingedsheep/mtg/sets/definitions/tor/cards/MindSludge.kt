package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mind Sludge
 * {4}{B}
 * Sorcery
 * Target player discards a card for each Swamp you control.
 */
val MindSludge = card("Mind Sludge") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card for each Swamp you control."
    spell {
        val t = target(Targets.Player)
        // The caster's Swamps, counted on resolution.
        val swamps = DynamicAmounts.battlefield(
            Player.You,
            GameObjectFilter.Land.withSubtype(Subtype.SWAMP)
        ).count()
        effect = Patterns.Hand.discardCards(swamps, t)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Eric Peterson"
        flavorText = "When you get into the swamp, the swamp gets into you."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34bf3c19-f148-4542-8505-604191fd5a02.jpg"
    }
}
