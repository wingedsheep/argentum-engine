package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fang Skulkin
 * {2}
 * Artifact Creature — Scarecrow
 * 2/1
 * {2}: Target black creature gains wither until end of turn.
 */
val FangSkulkin = card("Fang Skulkin") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 2
    toughness = 1
    oracleText = "{2}: Target black creature gains wither until end of turn. " +
        "(It deals damage to creatures in the form of -1/-1 counters.)"

    activatedAbility {
        cost = Costs.Mana("{2}")
        val creature = target(TargetFilter.Creature.withColor(Color.BLACK))
        effect = Effects.GrantKeyword(Keyword.WITHER, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "168"
        artist = "Ron Brown"
        flavorText = "\"Everything falls apart. But living things fall apart in the most fascinating ways.\"\n" +
            "—Mowagh the Gwyllion"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff5ed574-4ff2-4f67-8989-d3e47ba1d750.jpg"
    }
}
