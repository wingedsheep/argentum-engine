package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Mind Shatter
 * {X}{B}{B}
 * Sorcery
 * Target player discards X cards at random.
 *
 * Same shape as Mind Twist: gather the target player's hand, pick X at random (capped at the
 * hand size), discard them.
 */
val MindShatter = card("Mind Shatter") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards X cards at random."

    spell {
        val victim = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(zone = Zone.HAND, player = victim.asPlayer))
            val discarded = chooseRandom(DynamicAmounts.xValue(), from = hand)
            discard(discarded, victim.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Michael Sutfin"
        flavorText = "Dark thoughts hatch and twist within the mind, straining to take wing."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db6b2715-4d19-4980-8f5c-3ae20af6af72.jpg?1783942792"
    }
}
