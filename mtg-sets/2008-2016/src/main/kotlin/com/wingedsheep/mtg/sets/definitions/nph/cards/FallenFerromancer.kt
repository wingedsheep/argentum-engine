package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Fallen Ferromancer
 * {3}{R}
 * Creature — Phyrexian Human Shaman
 * 1/1
 *
 * Infect
 * {1}{R}, {T}: This creature deals 1 damage to any target.
 */
val FallenFerromancer = card("Fallen Ferromancer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Human Shaman"
    power = 1
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "{1}{R}, {T}: This creature deals 1 damage to any target."

    keywords(Keyword.INFECT)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b200986-f553-4156-8f5e-37678db09687.jpg?1783941308"
        ruling(
            "2011-06-01",
            "If Fallen Ferromancer's ability deals 1 damage to a creature, that damage will cause a -1/-1 " +
                "counter to be placed on the creature. If it deals 1 damage to a player, that player gets a " +
                "poison counter."
        )
    }
}
