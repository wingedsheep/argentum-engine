package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Skirk Ridge Exhumer
 * {1}{B}
 * Creature — Zombie Spellshaper
 * 1/1
 * {B}, {T}, Discard a card: Create a 1/1 black Zombie Goblin creature token named Festering Goblin.
 * It has "When this token dies, target creature gets -1/-1 until end of turn."
 *
 * The death trigger rides on the token itself (the Make Mischief Devil shape). Scryfall has no
 * token printing for the Festering Goblin token, so no token image is set.
 */
val SkirkRidgeExhumer = card("Skirk Ridge Exhumer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{B}, {T}, Discard a card: Create a 1/1 black Zombie Goblin creature token named " +
        "Festering Goblin. It has \"When this token dies, target creature gets -1/-1 until end of turn.\""

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie", "Goblin"),
            name = "Festering Goblin",
            triggeredAbilities = listOf(
                grantedTriggeredAbility {
                    trigger = Triggers.self.dies()
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.ModifyStats(
                        power = -1,
                        toughness = -1,
                        target = creature,
                        duration = Duration.EndOfTurn,
                    )
                    description = "When this token dies, target creature gets -1/-1 until end of turn."
                },
            ),
        )
        description = "{B}, {T}, Discard a card: Create a 1/1 black Zombie Goblin creature token named " +
            "Festering Goblin. It has \"When this token dies, target creature gets -1/-1 until end of turn.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Michael Phillippi"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e783332-ea4e-4330-ba91-d23e5a58a7eb.jpg?1783943112"
    }
}
