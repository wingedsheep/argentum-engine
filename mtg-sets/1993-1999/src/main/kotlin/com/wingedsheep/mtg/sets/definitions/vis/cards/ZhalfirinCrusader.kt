package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZhalfirinCrusader = card("Zhalfirin Crusader") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)\n" +
        "{1}{W}: The next 1 damage that would be dealt to this creature this turn is dealt to any target " +
        "instead."

    keywords(Keyword.FLANKING)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val recipient = target(Targets.Any)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Self),
            redirectTo = recipient,
            amount = 1
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Alan Rabinowitz"
        flavorText = "\"War is the crucible of leadership.\"\n—Rashida Scalebane"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8ed802f-6e54-4fed-a71e-6d404c2c664b.jpg?1783947002"
    }
}
