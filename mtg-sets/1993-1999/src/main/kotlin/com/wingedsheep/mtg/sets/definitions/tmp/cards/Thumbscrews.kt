package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Thumbscrews = card("Thumbscrews") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, if you have five or more cards in hand, this artifact deals 1 " +
        "damage to target opponent or planeswalker."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtLeast(5)
        val t = target(Targets.OpponentOrPlaneswalker)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "312"
        artist = "Charles Gillespie"
        flavorText = "\"We will start small, I think.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71025a6b-3aed-4943-a907-9584d135f6c0.jpg?1783946599"
        ruling("2004-10-04", "It checks the number of cards in your hand at the beginning of upkeep, and if you have 4 or fewer cards in hand it will not trigger. It checks again when it resolves and will not deal damage unless you still have 5 or more cards in hand.")
    }
}
