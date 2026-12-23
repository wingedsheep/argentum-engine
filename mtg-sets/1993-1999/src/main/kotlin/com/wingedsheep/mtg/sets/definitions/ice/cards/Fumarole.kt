package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Fumarole = card("Fumarole") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, pay 3 life.\n" +
        "Destroy target creature and target land."

    additionalCost(Costs.additional.PayLife(3))

    spell {
        val creature = target(TargetFilter.Creature)
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(creature) then Effects.Destroy(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "291"
        artist = "Drew Tucker"
        flavorText = "\"Too many of us have died in the explosions that wrack these hills.\"\n—Klazina Jansdotter, Leader of the Order of the Sacred Torch"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efa53e9a-0d7c-4d17-b2be-56930edfa2c2.jpg?1783947467"
        ruling("2008-10-01", "Fumarole can’t be cast unless you can target both a creature and a land. If there’s a permanent on the battlefield that’s both a creature and a land, it can be both targets.")
    }
}
