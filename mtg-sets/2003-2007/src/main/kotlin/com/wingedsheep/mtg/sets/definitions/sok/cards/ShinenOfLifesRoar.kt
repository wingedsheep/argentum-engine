package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShinenOfLifesRoar = card("Shinen of Life's Roar") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 2
    oracleText = "All creatures able to block this creature do so.\n" +
        "Channel — {2}{G}{G}, Discard this card: All creatures able to block target creature this turn do so."

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EVERY)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}{G}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.MustBeBlocked(t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a77d9516-7275-40df-8989-418933671263.jpg?1783944132"
    }
}
