package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Orcish Cannonade — Time Spiral #172
 * {1}{R}{R}
 * Instant
 * Orcish Cannonade deals 2 damage to any target and 3 damage to you.
 * Draw a card.
 *
 * The first sentence's two damage steps share a source, so they are dealt as one damage event;
 * [Effects.Sentences] keeps "Draw a card." its own instruction. An illegal target stops the whole
 * spell, so neither the 3 damage to you nor the draw happens.
 */
val OrcishCannonade = card("Orcish Cannonade") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Orcish Cannonade deals 2 damage to any target and 3 damage to you.\nDraw a card."

    spell {
        val victim = target(Targets.Any)
        effect = Effects.Sentences(
            Effects.DealDamage(2, victim) then Effects.DealDamage(3, EffectTarget.Controller),
            Effects.DrawCards(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "172"
        artist = "Pete Venters"
        flavorText = "\"Crispy! Scarback! Load another volcano-ball.\"\n—Stumphobbler Thuj, Orcish captain"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e40f99c-9608-4463-8c6f-c6e142f0d716.jpg?1783943218"
        ruling(
            "2021-03-19",
            "If the chosen target is an illegal target by the time Orcish Cannonade tries to resolve, the spell doesn't resolve. You don't draw a card, but you also don't take 3 damage."
        )
    }
}
