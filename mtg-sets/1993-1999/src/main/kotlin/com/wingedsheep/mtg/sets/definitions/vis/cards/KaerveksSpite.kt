package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KaerveksSpite = card("Kaervek's Spite") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice all permanents you control and discard your " +
        "hand.\n" +
        "Target player loses 5 life."

    additionalCost(Costs.additional.SacrificeAll(GameObjectFilter.Permanent))
    additionalCost(Costs.additional.DiscardHand)

    spell {
        val player = target(Targets.Player)
        effect = Effects.LoseLife(5, player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Bryan Talbot"
        flavorText = "\"The end justifies the means. What do I care if I rule over the dead rather than over the living? The dead ask fewer questions.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d385b9e5-e13d-4098-ba74-ea55bde164d9.jpg?1783946993"
        ruling("2004-10-04", "The sacrifice of all your permanents and discarding of your hand is part of the cost and is paid on casting. You do not have a choice to pay this cost zero times or more than one time in order to multiply the effect.")
        ruling("2004-10-04", "As always, you can’t sacrifice things you do not control.")
    }
}
