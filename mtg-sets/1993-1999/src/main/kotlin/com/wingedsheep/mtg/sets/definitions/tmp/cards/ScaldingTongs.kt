package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ScaldingTongs = card("Scalding Tongs") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, if you have three or fewer cards in hand, this artifact deals 1 " +
        "damage to target opponent or planeswalker."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtMost(3)
        val t = target(Targets.OpponentOrPlaneswalker)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "307"
        artist = "Randy Gallegos"
        flavorText = "\"This has nothing to do with what you know and everything to do with what I wish.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34136f2c-3edd-4ca3-b1ef-1fdcaa4518a0.jpg?1783946601"
        ruling("2004-10-04", "You target one opposing player each time the ability triggers.")
        ruling("2004-10-04", "It checks the number of cards in your hand at the beginning of upkeep and does not trigger at all if you have more than three. It checks again on resolution and does not deal damage unless you still have 3 or fewer cards.")
    }
}
