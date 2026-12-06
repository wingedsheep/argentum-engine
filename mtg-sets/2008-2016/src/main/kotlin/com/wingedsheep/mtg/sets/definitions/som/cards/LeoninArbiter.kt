package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Leonin Arbiter
 * {1}{W}
 * Creature — Cat Cleric
 * 2/2
 * Players can't search libraries. Any player may pay {2} for that player to ignore this effect
 * until end of turn.
 *
 * The {2} is the CR 116.2d special action — any player, any time they have priority, no stack —
 * freeing only the payer, from this Arbiter only, for the rest of the turn.
 */
val LeoninArbiter = card("Leonin Arbiter") {
    manaCost = "{1}{W}"
    typeLine = "Creature — Cat Cleric"
    power = 2
    toughness = 2
    oracleText = "Players can't search libraries. Any player may pay {2} for that player to ignore this effect until end of turn."

    staticAbility {
        ability = PlayersCantSearchLibraries(affected = Player.Each, ignoreCost = ManaCost.parse("{2}"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Shelly Wan"
        flavorText = "\"Our people are torn by infighting. Until the two sides reconcile, our laws can carry no meaning.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b0453cd-62ab-41ba-8d9c-9d6d25dc9a56.jpg?1783941744"
    }
}
