package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RavenousBaboons = card("Ravenous Baboons") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Monkey"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, destroy target nonbasic land."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Land.nonbasic())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Daren Bader"
        flavorText = "Build something and the baboons will tear it down. Leave the pieces lying and they will scatter them."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d00b68b-8b6a-48c9-8911-2a3270897091.jpg?1783946509"
        ruling("2004-10-04", "If there is no non-basic land to destroy, the ability does nothing.")
        ruling("2004-10-04", "You have to pick one of your own non-basic lands if the opponent does not have any and you do.")
    }
}
