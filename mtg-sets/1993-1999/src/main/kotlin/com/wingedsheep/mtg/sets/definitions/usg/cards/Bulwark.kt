package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity

val Bulwark = card("Bulwark") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, this enchantment deals X damage to target opponent, where X is " +
        "the number of cards in your hand minus the number of cards in that player's hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(
            DynamicAmounts.cardsInYourHand() - DynamicAmounts.count(t.asPlayer, Zone.HAND),
            t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "178"
        artist = "Brian Snõddy"
        flavorText = "\"It will be the goblin's first bath, and its last.\"\n—Fire Eye, viashino bey"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2041b95-ec5b-4512-b012-f875ca686669.jpg?1783946333"
        ruling("2004-10-04", "Counts cards during resolution.")
    }
}
