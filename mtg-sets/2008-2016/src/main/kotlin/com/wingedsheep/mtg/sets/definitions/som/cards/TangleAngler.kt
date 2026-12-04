package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tangle Angler
 * {3}{G}
 * Creature — Phyrexian Horror
 * 1/5
 *
 * Infect
 * {G}: Target creature blocks this creature this turn if able.
 */
val TangleAngler = card("Tangle Angler") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Horror"
    power = 1
    toughness = 5
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "{G}: Target creature blocks this creature this turn if able."

    keywords(Keyword.INFECT)

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Mana("{G}")
        effect = Effects.ForceBlock(creature)
        description = "{G}: Target creature blocks this creature this turn if able."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Igor Kieryluk"
        flavorText = "A plague on the curious."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b678bd68-e866-4081-95f9-2bd93a84d400.jpg?1783941716"
    }
}
