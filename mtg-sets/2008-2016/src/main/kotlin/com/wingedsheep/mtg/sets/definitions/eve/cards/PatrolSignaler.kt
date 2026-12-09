package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Patrol Signaler
 * {1}{W}
 * Creature — Kithkin Soldier
 * 1/1
 * {1}{W}, {Q}: Create a 1/1 white Kithkin Soldier creature token. ({Q} is the untap symbol.)
 *
 * `{Q}` is [Costs.Untap]: the Signaler must already be tapped (typically from attacking) to pay it.
 */
val PatrolSignaler = card("Patrol Signaler") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 1
    toughness = 1
    oracleText = "{1}{W}, {Q}: Create a 1/1 white Kithkin Soldier creature token. ({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Untap)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kithkin", "Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/a/d/ad29eb21-7ee3-4a67-9601-a62ea0cbe4c0.jpg?1783942839",
        )
        description = "{1}{W}, {Q}: Create a 1/1 white Kithkin Soldier creature token."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Steve Prescott"
        flavorText = "Many a keen-eared bogle has run afoul of a clever and silently orchestrated kithkin ambush."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3fd4ccb-e632-4fa0-8e36-6103806f020c.jpg"
    }
}
