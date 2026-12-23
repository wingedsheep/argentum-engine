package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BountyOfTheHunt = card("Bounty of the Hunt") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "You may exile a green card from your hand rather than pay this spell's mana cost.\n" +
        "Distribute three +1/+1 counters among one, two, or three target creatures. For each +1/+1 counter " +
        "you put on a creature this way, remove a +1/+1 counter from that creature at the beginning of the " +
        "next cleanup step."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 1,
                filter = GameObjectFilter.Any.withColor(Color.GREEN),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        target = TargetObject(filter = TargetFilter.Creature, count = 3, minCount = 1)
        effect = Effects.DistributeCountersAmongTargets(3, removeAtStep = Step.CLEANUP)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21ed522a-cf5a-41e1-9677-1226f689ec9c.jpg?1783947174"
    }
}
