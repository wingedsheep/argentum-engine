package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val MoggAlarm = card("Mogg Alarm") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "You may sacrifice two Mountains rather than pay this spell's mana cost.\n" +
        "Create two 1/1 red Goblin creature tokens."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.SacrificePermanent(Filters.MountainCard, count = 2))
    )

    spell {
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Dave Dorman"
        flavorText = "They make mountains into mogg holes."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f246e128-0a43-478a-a232-51020fab76d5.jpg?1783945817"
    }
}
