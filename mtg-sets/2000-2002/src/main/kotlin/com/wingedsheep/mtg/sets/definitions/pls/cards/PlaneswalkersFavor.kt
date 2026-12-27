package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PlaneswalkersFavor = card("Planeswalker's Favor") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{3}{G}: Target opponent reveals a card at random from their hand. Target creature gets +X/+X " +
        "until end of turn, where X is the revealed card's mana value."

    activatedAbility {
        cost = Costs.Mana("{3}{G}")
        val opponent = target(Targets.Opponent)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed) {
                val bonus = DynamicAmounts.manaValueSumOf(revealed)
                run(Effects.ModifyStats(bonus, bonus, creature))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Rebecca Guay"
        flavorText = "Freyalise strengthens her faithful."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3387540-93bf-451e-8e7a-fc78caab42b0.jpg?1783945612"
        ruling("2004-10-04", "If the opponent has no cards in hand, then X is zero.")
    }
}
